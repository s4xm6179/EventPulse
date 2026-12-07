package com.saksham.eventpulse.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.core.UserPreferences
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
    private val context: Context? = null,
    private val userPreferences: UserPreferences? = null,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) : UserRepository {

    private val _userProfile = MutableStateFlow(UserProfile())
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
            val chosenRole = if (role == UserRole.ORGANIZER) UserRole.ORGANIZER else UserRole.STUDENT

            val authResult = try {
                auth.createUserWithEmailAndPassword(email, password).await()
            } catch (e: FirebaseAuthUserCollisionException) {
                // Auto sign-in if Auth account exists but Firestore doc is missing
                auth.signInWithEmailAndPassword(email, password).await()
            }

            val firebaseUser = authResult.user ?: return Resource.Error("User creation failed.")
            val uid = firebaseUser.uid

            try {
                firebaseUser.sendEmailVerification().await()
            } catch (_: Exception) {}

            val profileData = hashMapOf(
                "uid" to uid,
                "fullName" to fullName,
                "email" to email,
                "photoUrl" to null,
                "universityId" to university.lowercase().replace(" ", "_"),
                "universityName" to university.ifBlank { "University" },
                "department" to department,
                "role" to chosenRole.name,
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
                universityId = university.lowercase().replace(" ", "_"),
                universityName = university.ifBlank { "University" },
                department = department,
                role = chosenRole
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

            val docSnapshot = firestore.collection("users").document(uid).get().await()

            val profile = if (docSnapshot.exists()) {
                val fullName = docSnapshot.getString("fullName") ?: ""
                val userEmail = docSnapshot.getString("email") ?: firebaseUser.email ?: ""
                val photoUrl = docSnapshot.getString("photoUrl")
                val universityName = docSnapshot.getString("universityName") ?: "University"
                val department = docSnapshot.getString("department") ?: ""
                val roleString = docSnapshot.getString("role") ?: "STUDENT"

                val parsedRole = when (roleString.uppercase()) {
                    "ORGANIZER", "EVENT_ORGANIZER", "ORGANISER" -> UserRole.ORGANIZER
                    "ADMIN", "SUPER_ADMIN" -> UserRole.ADMIN
                    else -> UserRole.STUDENT
                }

                UserProfile(
                    uid = uid,
                    fullName = fullName.ifBlank { firebaseUser.displayName ?: email.substringBefore("@") },
                    email = userEmail,
                    photoUrl = photoUrl,
                    universityId = docSnapshot.getString("universityId") ?: "",
                    universityName = universityName,
                    department = department,
                    role = parsedRole
                )
            } else {
                val fallbackProfile = UserProfile(
                    uid = uid,
                    fullName = firebaseUser.displayName ?: email.substringBefore("@"),
                    email = firebaseUser.email ?: email,
                    role = UserRole.STUDENT
                )
                val fallbackData = hashMapOf(
                    "uid" to uid,
                    "fullName" to fallbackProfile.fullName,
                    "email" to fallbackProfile.email,
                    "role" to "STUDENT",
                    "accountStatus" to "ACTIVE",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection("users").document(uid).set(fallbackData).await()
                fallbackProfile
            }

            userPreferences?.setLoggedIn(
                loggedIn = true,
                email = profile.email,
                name = profile.fullName,
                university = profile.universityName,
                department = profile.department ?: "",
                role = profile.role.name,
                photoUrl = profile.photoUrl ?: ""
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
            _userProfile.value = UserProfile()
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
                val universityName = docSnapshot.getString("universityName") ?: "University"
                val department = docSnapshot.getString("department") ?: ""
                val roleString = docSnapshot.getString("role") ?: "STUDENT"

                val parsedRole = when (roleString.uppercase()) {
                    "ORGANIZER", "EVENT_ORGANIZER", "ORGANISER" -> UserRole.ORGANIZER
                    "ADMIN", "SUPER_ADMIN" -> UserRole.ADMIN
                    else -> UserRole.STUDENT
                }

                val profile = UserProfile(
                    uid = currentUser.uid,
                    fullName = fullName.ifBlank { currentUser.displayName ?: email.substringBefore("@") },
                    email = email,
                    photoUrl = photoUrl,
                    universityId = docSnapshot.getString("universityId") ?: "",
                    universityName = universityName,
                    department = department,
                    role = parsedRole
                )

                _userProfile.value = profile
                userPreferences?.setLoggedIn(
                    loggedIn = true,
                    email = profile.email,
                    name = profile.fullName,
                    university = profile.universityName,
                    department = profile.department ?: "",
                    role = profile.role.name,
                    photoUrl = profile.photoUrl ?: ""
                )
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
        val updated = current.copy(
            fullName = name.ifEmpty { current.fullName },
            email = email.ifEmpty { current.email },
            universityName = university.ifEmpty { current.universityName },
            department = department.ifEmpty { current.department },
            role = role,
            updatedAt = System.currentTimeMillis()
        )
        _userProfile.value = updated

        val currentUser = auth.currentUser
        if (currentUser != null) {
            try {
                firestore.collection("users").document(currentUser.uid).update("role", role.name).await()
            } catch (_: Exception) {}
        }
    }

    override suspend fun updateProfile(profile: UserProfile): Resource<UserProfile> {
        val currentUser = auth.currentUser ?: return Resource.Error("User not signed in.")
        return try {
            val photoUrlToSave = if (context != null && !profile.photoUrl.isNullOrBlank()) {
                com.saksham.eventpulse.data.remote.ImageStorageUploader.processAndUploadImage(
                    context, profile.photoUrl, "avatars/${currentUser.uid}.jpg"
                )
            } else {
                profile.photoUrl
            }

            val savedProfile = profile.copy(photoUrl = photoUrlToSave)

            val updateData = hashMapOf<String, Any?>(
                "fullName" to savedProfile.fullName,
                "photoUrl" to savedProfile.photoUrl,
                "universityId" to savedProfile.universityId,
                "universityName" to savedProfile.universityName,
                "department" to (savedProfile.department ?: ""),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            firestore.collection("users").document(currentUser.uid).update(updateData).await()

            _userProfile.value = savedProfile.copy(updatedAt = System.currentTimeMillis())
            userPreferences?.setUserDetails(
                name = savedProfile.fullName,
                email = savedProfile.email,
                university = savedProfile.universityName,
                department = savedProfile.department ?: "",
                role = savedProfile.role.name,
                photoUrl = savedProfile.photoUrl ?: ""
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
