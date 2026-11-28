package com.saksham.eventpulse.data.repository

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.data.sample.SampleData
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
import com.saksham.eventpulse.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserRepositoryImpl : UserRepository {

    private val _userProfile = MutableStateFlow(SampleData.sampleUser)
    private val _notifications = MutableStateFlow(SampleData.sampleNotifications.toMutableList())

    override fun observeCurrentUser(): Flow<UserProfile> = _userProfile.asStateFlow()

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
        _userProfile.value = profile.copy(updatedAt = System.currentTimeMillis())
        return Resource.Success(_userProfile.value)
    }

    override fun observeNotifications(): Flow<List<AppNotification>> = _notifications.asStateFlow()

    override suspend fun addNotification(notification: AppNotification) {
        val currentList = _notifications.value.toMutableList()
        currentList.add(0, notification)
        _notifications.value = currentList
    }

    override suspend fun markNotificationAsRead(notificationId: String) {
        val updated = _notifications.value.map { notif ->
            if (notif.id == notificationId) notif.copy(isRead = true)
            else notif
        }
        _notifications.value = updated.toMutableList()
    }

    override suspend fun markAllNotificationsAsRead() {
        val updated = _notifications.value.map { notif ->
            notif.copy(isRead = true)
        }
        _notifications.value = updated.toMutableList()
    }
}
