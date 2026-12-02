package com.saksham.eventpulse.data.repository

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.core.UserPreferences
import com.saksham.eventpulse.data.remote.api.ApiClient
import com.saksham.eventpulse.data.remote.dto.LoginRequestDto
import com.saksham.eventpulse.data.remote.dto.RefreshTokenRequestDto
import com.saksham.eventpulse.data.remote.dto.RegisterRequestDto
import com.saksham.eventpulse.data.remote.dto.UpdateProfileRequestDto
import com.saksham.eventpulse.data.remote.dto.parseApiError
import com.saksham.eventpulse.data.remote.dto.toDomain
import com.saksham.eventpulse.data.sample.SampleData
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.io.IOException

class UserRepositoryImpl(
    private val userPreferences: UserPreferences? = null
) : UserRepository {

    private val _userProfile = MutableStateFlow(SampleData.sampleUser)
    private val _notifications = MutableStateFlow(SampleData.sampleNotifications.toMutableList())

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
            val backendRole = when (role) {
                UserRole.ORGANIZER -> "EVENT_ORGANIZER"
                UserRole.ADMIN -> "SUPER_ADMIN"
                else -> "STUDENT"
            }
            val request = RegisterRequestDto(
                fullName = fullName,
                email = email,
                password = password,
                universityName = university.ifBlank { null },
                department = department.ifBlank { null },
                role = backendRole
            )
            val response = ApiClient.authApi.register(request)
            if (response.isSuccessful && response.body()?.success == true) {
                val authData = response.body()!!.data!!
                val profile = authData.user.toDomain()

                ApiClient.setAuthToken(authData.accessToken)
                userPreferences?.saveAuthTokens(authData.accessToken, authData.refreshToken, profile.uid)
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
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Registration failed.")
        }
    }

    override suspend fun signIn(
        email: String,
        password: String
    ): Resource<UserProfile> {
        return try {
            val request = LoginRequestDto(email = email, password = password)
            val response = ApiClient.authApi.login(request)
            if (response.isSuccessful && response.body()?.success == true) {
                val authData = response.body()!!.data!!
                val profile = authData.user.toDomain()

                ApiClient.setAuthToken(authData.accessToken)
                userPreferences?.saveAuthTokens(authData.accessToken, authData.refreshToken, profile.uid)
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
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Authentication failed.")
        }
    }

    override suspend fun signOut(): Resource<Unit> {
        try {
            val storedRefresh = userPreferences?.refreshToken?.first() ?: ""
            if (storedRefresh.isNotBlank()) {
                ApiClient.authApi.logout(RefreshTokenRequestDto(storedRefresh))
            }
        } catch (_: Exception) {}

        ApiClient.setAuthToken(null)
        userPreferences?.clearSession()
        _userProfile.value = SampleData.sampleUser
        _notifications.value = mutableListOf()
        return Resource.Success(Unit)
    }

    override suspend fun restoreSession(): Boolean {
        if (userPreferences == null) return false
        val storedServerUrl = userPreferences.serverUrl.first()
        if (storedServerUrl.isNotBlank()) {
            ApiClient.setServerUrl(storedServerUrl)
        }

        val storedAccess = userPreferences.accessToken.first()
        val storedRefresh = userPreferences.refreshToken.first()

        if (storedAccess.isBlank()) {
            ApiClient.setAuthToken(null)
            return false
        }

        ApiClient.setAuthToken(storedAccess)
        return try {
            val response = ApiClient.profileApi.getProfile()
            if (response.isSuccessful && response.body()?.success == true) {
                val profile = response.body()!!.data!!.toDomain()
                _userProfile.value = profile
                refreshNotifications()
                true
            } else if (response.code() == 401 && storedRefresh.isNotBlank()) {
                // Token expired - attempt token refresh
                val refreshRes = ApiClient.authApi.refreshToken(RefreshTokenRequestDto(storedRefresh))
                if (refreshRes.isSuccessful && refreshRes.body()?.success == true) {
                    val tokenMap = refreshRes.body()!!.data!!
                    val newAccess = tokenMap["accessToken"] ?: ""
                    val newRefresh = tokenMap["refreshToken"] ?: ""

                    if (newAccess.isNotBlank()) {
                        ApiClient.setAuthToken(newAccess)
                        userPreferences.saveAuthTokens(newAccess, newRefresh)

                        val retryProfile = ApiClient.profileApi.getProfile()
                        if (retryProfile.isSuccessful && retryProfile.body()?.success == true) {
                            _userProfile.value = retryProfile.body()!!.data!!.toDomain()
                            refreshNotifications()
                            return true
                        }
                    }
                }
                userPreferences.clearSession()
                ApiClient.setAuthToken(null)
                false
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Resource<Unit> {
        return Resource.Success(Unit)
    }

    override suspend fun sendEmailVerification(): Resource<Unit> {
        return Resource.Success(Unit)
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
            fullName = if (name.isNotEmpty()) name else current.fullName,
            email = if (email.isNotEmpty()) email else current.email,
            universityName = if (university.isNotEmpty()) university else current.universityName,
            department = if (department.isNotEmpty()) department else current.department,
            role = role,
            updatedAt = System.currentTimeMillis()
        )
    }

    override suspend fun updateProfile(profile: UserProfile): Resource<UserProfile> {
        return try {
            val response = ApiClient.profileApi.updateProfile(
                UpdateProfileRequestDto(
                    fullName = profile.fullName,
                    universityName = profile.universityName,
                    department = profile.department
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val updatedDomain = response.body()!!.data!!.toDomain()
                _userProfile.value = updatedDomain
                userPreferences?.setUserDetails(
                    name = updatedDomain.fullName,
                    email = updatedDomain.email,
                    university = updatedDomain.universityName,
                    department = updatedDomain.department ?: "",
                    role = updatedDomain.role.name
                )
                Resource.Success(updatedDomain)
            } else {
                _userProfile.value = profile.copy(updatedAt = System.currentTimeMillis())
                Resource.Success(_userProfile.value)
            }
        } catch (e: Exception) {
            _userProfile.value = profile.copy(updatedAt = System.currentTimeMillis())
            Resource.Success(_userProfile.value)
        }
    }

    override fun observeNotifications(): Flow<List<AppNotification>> = _notifications.asStateFlow()

    override suspend fun refreshNotifications(): Resource<List<AppNotification>> {
        val token = ApiClient.getAuthToken()
        if (token.isNullOrBlank()) {
            return Resource.Success(_notifications.value)
        }
        return try {
            val response = ApiClient.notificationApi.getNotifications()
            if (response.isSuccessful && response.body()?.success == true) {
                val dtos = response.body()!!.data ?: emptyList()
                val domainList = dtos.map { it.toDomain() }
                _notifications.value = domainList.toMutableList()
                Resource.Success(domainList)
            } else {
                Resource.Error(parseApiError(response))
            }
        } catch (e: IOException) {
            Resource.Error(ApiClient.getFriendlyNetworkErrorMessage())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch notifications.")
        }
    }

    override suspend fun addNotification(notification: AppNotification) {
        val currentList = _notifications.value.toMutableList()
        currentList.add(0, notification)
        _notifications.value = currentList
    }

    override suspend fun markNotificationAsRead(notificationId: String) {
        val token = ApiClient.getAuthToken()
        if (!token.isNullOrBlank()) {
            try {
                ApiClient.notificationApi.markNotificationAsRead(notificationId)
            } catch (_: Exception) {}
        }
        val updated = _notifications.value.map { notif ->
            if (notif.id == notificationId) notif.copy(isRead = true)
            else notif
        }
        _notifications.value = updated.toMutableList()
    }

    override suspend fun markAllNotificationsAsRead() {
        val token = ApiClient.getAuthToken()
        if (!token.isNullOrBlank()) {
            try {
                ApiClient.notificationApi.markAllNotificationsAsRead()
            } catch (_: Exception) {}
        }
        val updated = _notifications.value.map { notif ->
            notif.copy(isRead = true)
        }
        _notifications.value = updated.toMutableList()
    }
}
