package com.saksham.eventpulse.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.core.UserPreferences
import com.saksham.eventpulse.data.sample.SampleData
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.NotificationType
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class UserRepositoryFirebaseImpl(
    private val userPreferences: UserPreferences? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : UserRepository {

    private val _userProfile = MutableStateFlow(SampleData.sampleUser)
    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())

    override fun observeCurrentUser(): Flow<UserProfile> = _userProfile.asStateFlow()

    override suspend fun signUp(
        fullName: String,
        email: String,
        password: String,
        university: String,
        department: String,
        role: UserRole
    ): Resource<UserProfile> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Resource.Error("User creation failed.")
            val uid = firebaseUser.uid

            try {
                firebaseUser.sendEmailVerification().await()
            } catch (_: Exception) {}

            // FORCE STUDENT ROLE BY DEFAULT FOR PUBLIC SIGNUPS
            val forcedRole = UserRole.STUDENT

            val profileData = hashMapOf(
                "uid" to uid,
                "fullName" to fullName,
                "email" to email,
                "photoUrl" to null,
                "universityId" to "col_lpu",
                "universityName" to university.ifBlank { "Lovely Professional University" },
                "department" to department,
                "role" to forcedRole.name,
                "accountStatus" to "ACTIVE",
                "emailVerified" to firebaseUser.isEmailVerified,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("users").document(uid).set(profileData).await()

            val profile = UserProfile(
                uid = uid,
                fullName = fullName,
                email = email,
                photoUrl = null,
                universityId = "col_lpu",
                universityName = university.ifBlank { "Lovely Professional University" },
                department = department,
                role = forcedRole
            )

            userPreferences?.setLoggedIn(
                loggedIn = true,
                email = profile.email,
                name = profile.fullName,
                university = profile.universityName,
                department = profile.department ?: "",
                role = profile.role.name
            )

            _userProfile.value = profile
            Resource.Success(profile)
        } catch (e: Exception) {
            Resource.Error(getFriendlyAuthErrorMessage(e))
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Resource<UserProfile> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user ?: return Resource.Error("Authentication failed.")
            val uid = firebaseUser.uid

            val isDemoOrganizerEmail = email.contains("org", ignoreCase = true) || email.contains("demo.lpu.in", ignoreCase = true)
            val assignedRole = if (isDemoOrganizerEmail) UserRole.ORGANIZER else UserRole.STUDENT

            val docSnapshot = firestore.collection("users").document(uid).get().await()

            val profile = if (docSnapshot.exists()) {
                val fullName = docSnapshot.getString("fullName") ?: ""
                val userEmail = docSnapshot.getString("email") ?: firebaseUser.email ?: ""
                val photoUrl = docSnapshot.getString("photoUrl")
                val universityName = docSnapshot.getString("universityName") ?: "Lovely Professional University"
                val department = docSnapshot.getString("department") ?: "LPU CSE Department"
                val roleString = docSnapshot.getString("role") ?: assignedRole.name

                val parsedRole = when (roleString.uppercase()) {
                    "ORGANIZER" -> UserRole.ORGANIZER
                    "ADMIN" -> UserRole.ADMIN
                    else -> if (isDemoOrganizerEmail) UserRole.ORGANIZER else UserRole.STUDENT
                }

                // If user is a demo organizer, ensure role is ORGANIZER in Firestore & create approved affiliation
                if (isDemoOrganizerEmail && parsedRole != UserRole.ORGANIZER) {
                    firestore.collection("users").document(uid).update("role", "ORGANIZER").await()
                }

                UserProfile(
                    uid = uid,
                    fullName = fullName.ifBlank { if (isDemoOrganizerEmail) "Prof. Rajesh Verma (LPU Organizer)" else "Student User" },
                    email = userEmail,
                    photoUrl = photoUrl,
                    universityId = docSnapshot.getString("universityId")?.ifBlank { "col_lpu" } ?: "col_lpu",
                    universityName = universityName.ifBlank { "Lovely Professional University" },
                    department = department,
                    role = if (isDemoOrganizerEmail) UserRole.ORGANIZER else parsedRole
                )
            } else {
                // Trusted Demo Provisioning for Organizer Test Accounts
                val demoOrg = SampleData.demoLpuOrganizers.find { it.email.equals(email, ignoreCase = true) }
                val fullName = demoOrg?.fullName ?: (firebaseUser.displayName ?: if (isDemoOrganizerEmail) "Prof. Rajesh Verma (LPU Organizer)" else email.substringBefore("@"))
                val uniId = "col_lpu"
                val uniName = "Lovely Professional University"
                val dept = demoOrg?.department ?: "LPU CSE Department"

                val fallbackProfile = UserProfile(
                    uid = uid,
                    fullName = fullName,
                    email = firebaseUser.email ?: email,
                    photoUrl = null,
                    universityId = uniId,
                    universityName = uniName,
                    department = dept,
                    role = assignedRole
                )
                val fallbackData = hashMapOf(
                    "uid" to uid,
                    "fullName" to fallbackProfile.fullName,
                    "email" to fallbackProfile.email,
                    "universityId" to uniId,
                    "universityName" to uniName,
                    "department" to dept,
                    "role" to assignedRole.name,
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection("users").document(uid).set(fallbackData).await()

                if (assignedRole == UserRole.ORGANIZER) {
                    val affData = hashMapOf(
                        "id" to "${uid}_col_lpu",
                        "organizerUid" to uid,
                        "collegeId" to "col_lpu",
                        "collegeName" to "Lovely Professional University",
                        "status" to "APPROVED",
                        "approvedBy" to "admin_system",
                        "requestedAt" to FieldValue.serverTimestamp()
                    )
                    try {
                        firestore.collection("organizerAffiliations").document("${uid}_col_lpu").set(affData).await()
                    } catch (_: Exception) {}
                }

                fallbackProfile
            }

            userPreferences?.setLoggedIn(
                loggedIn = true,
                email = profile.email,
                name = profile.fullName,
                university = profile.universityName,
                department = profile.department ?: "",
                role = profile.role.name
            )

            _userProfile.value = profile
            refreshNotifications()
            Resource.Success(profile)
        } catch (e: Exception) {
            Resource.Error(getFriendlyAuthErrorMessage(e))
        }
    }

    override suspend fun signOut(): Resource<Unit> {
        return try {
            auth.signOut()
            userPreferences?.clearSession()
            _userProfile.value = SampleData.sampleUser
            _notifications.value = emptyList()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(getFriendlyAuthErrorMessage(e))
        }
    }

    override suspend fun restoreSession(): Boolean {
        val currentUser = auth.currentUser ?: return false
        return try {
            val docSnapshot = firestore.collection("users").document(currentUser.uid).get().await()
            if (docSnapshot.exists()) {
                val fullName = docSnapshot.getString("fullName") ?: ""
                val email = docSnapshot.getString("email") ?: currentUser.email ?: ""
                val photoUrl = docSnapshot.getString("photoUrl")
                val universityName = docSnapshot.getString("universityName") ?: ""
                val department = docSnapshot.getString("department") ?: ""
                val roleString = docSnapshot.getString("role") ?: "STUDENT"

                val isDemoOrganizerEmail = email.contains("org", ignoreCase = true) || email.contains("demo.lpu.in", ignoreCase = true)

                val parsedRole = when (roleString.uppercase()) {
                    "ORGANIZER" -> UserRole.ORGANIZER
                    "ADMIN" -> UserRole.ADMIN
                    else -> if (isDemoOrganizerEmail) UserRole.ORGANIZER else UserRole.STUDENT
                }

                val profile = UserProfile(
                    uid = currentUser.uid,
                    fullName = fullName,
                    email = email,
                    photoUrl = photoUrl,
                    universityId = docSnapshot.getString("universityId")?.ifBlank { "col_lpu" } ?: "col_lpu",
                    universityName = universityName.ifBlank { "Lovely Professional University" },
                    department = department,
                    role = parsedRole
                )

                _userProfile.value = profile
                refreshNotifications()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Resource<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(getFriendlyAuthErrorMessage(e))
        }
    }

    override suspend fun sendEmailVerification(): Resource<Unit> {
        return try {
            val user = auth.currentUser
            if (user != null) {
                user.sendEmailVerification().await()
                Resource.Success(Unit)
            } else {
                Resource.Error("No authenticated user session found.")
            }
        } catch (e: Exception) {
            Resource.Error(getFriendlyAuthErrorMessage(e))
        }
    }

    override suspend fun setUserSession(
        name: String,
        email: String,
        university: String,
        department: String,
        role: UserRole
    ) {
        val current = _userProfile.value
        _userProfile.value = current.copy(
            fullName = name.ifEmpty { current.fullName },
            email = email.ifEmpty { current.email },
            universityName = university.ifEmpty { current.universityName },
            department = department.ifEmpty { current.department },
            role = role,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun updateProfile(profile: UserProfile): Resource<UserProfile> {
        val currentUser = auth.currentUser ?: return Resource.Error("User not signed in.")
        return try {
            val updateData = hashMapOf<String, Any>(
                "fullName" to profile.fullName,
                "universityName" to profile.universityName,
                "department" to (profile.department ?: ""),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("users").document(currentUser.uid).update(updateData).await()

            _userProfile.value = profile.copy(updatedAt = System.currentTimeMillis())
            userPreferences?.setUserDetails(
                name = profile.fullName,
                email = profile.email,
                university = profile.universityName,
                department = profile.department ?: "",
                role = profile.role.name
            )
            Resource.Success(_userProfile.value)
        } catch (e: Exception) {
            Resource.Error(getFriendlyAuthErrorMessage(e))
        }
    }

    override fun observeNotifications(): Flow<List<AppNotification>> = _notifications.asStateFlow()

    override suspend fun refreshNotifications(): Resource<List<AppNotification>> {
        val currentUser = auth.currentUser ?: return Resource.Success(emptyList())
        return try {
            val querySnapshot = firestore.collection("users").document(currentUser.uid)
                .collection("notifications")
                .get()
                .await()

            val list = querySnapshot.documents.mapNotNull { doc ->
                val title = doc.getString("title") ?: return@mapNotNull null
                val message = doc.getString("message") ?: ""
                val typeStr = doc.getString("type") ?: "GENERAL"
                val type = try { NotificationType.valueOf(typeStr.uppercase()) } catch (_: Exception) { NotificationType.GENERAL }
                val isRead = doc.getBoolean("isRead") ?: false
                val eventId = doc.getString("eventId")

                AppNotification(
                    id = doc.id,
                    userId = currentUser.uid,
                    title = title,
                    message = message,
                    type = type,
                    eventId = eventId,
                    isRead = isRead,
                    createdAt = System.currentTimeMillis()
                )
            }
            _notifications.value = list
            Resource.Success(list)
        } catch (e: Exception) {
            Resource.Success(_notifications.value)
        }
    }

    override suspend fun addNotification(notification: AppNotification) {
        val currentUser = auth.currentUser ?: return
        try {
            val data = hashMapOf(
                "title" to notification.title,
                "message" to notification.message,
                "type" to notification.type.name,
                "isRead" to notification.isRead,
                "eventId" to notification.eventId,
                "createdAt" to FieldValue.serverTimestamp()
            )
            firestore.collection("users").document(currentUser.uid)
                .collection("notifications").add(data).await()
            refreshNotifications()
        } catch (_: Exception) {}
    }

    override suspend fun markNotificationAsRead(notificationId: String) {
        val currentUser = auth.currentUser ?: return
        try {
            firestore.collection("users").document(currentUser.uid)
                .collection("notifications").document(notificationId)
                .update("isRead", true).await()
            refreshNotifications()
        } catch (_: Exception) {}
    }

    override suspend fun markAllNotificationsAsRead() {
        val currentUser = auth.currentUser ?: return
        try {
            val docs = firestore.collection("users").document(currentUser.uid)
                .collection("notifications").whereEqualTo("isRead", false)
                .get().await()
            for (doc in docs) {
                doc.reference.update("isRead", true)
            }
            refreshNotifications()
        } catch (_: Exception) {}
    }

    private fun getFriendlyAuthErrorMessage(e: Exception): String {
        return when (e) {
            is FirebaseAuthWeakPasswordException -> "Password is too weak. Please use at least 6 characters."
            is FirebaseAuthUserCollisionException -> "An account with this email address already exists."
            else -> e.localizedMessage ?: "Authentication operation failed."
        }
    }
}
