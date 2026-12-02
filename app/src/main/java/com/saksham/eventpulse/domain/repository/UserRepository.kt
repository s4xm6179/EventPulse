package com.saksham.eventpulse.domain.repository

import com.saksham.eventpulse.core.Resource
import com.saksham.eventpulse.domain.model.AppNotification
import com.saksham.eventpulse.domain.model.UserProfile
import com.saksham.eventpulse.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeCurrentUser(): Flow<UserProfile>
    suspend fun setUserSession(name: String, email: String, university: String, department: String, role: UserRole = UserRole.STUDENT)
    suspend fun updateProfile(profile: UserProfile): Resource<UserProfile>

    // Authentication methods
    suspend fun signUp(fullName: String, email: String, password: String, university: String, department: String, role: UserRole): Resource<UserProfile>
    suspend fun signIn(email: String, password: String): Resource<UserProfile>
    suspend fun signOut(): Resource<Unit>
    suspend fun restoreSession(): Boolean
    suspend fun sendPasswordResetEmail(email: String): Resource<Unit>
    suspend fun sendEmailVerification(): Resource<Unit>

    fun observeNotifications(): Flow<List<AppNotification>>
    suspend fun refreshNotifications(): Resource<List<AppNotification>>
    suspend fun addNotification(notification: AppNotification)
    suspend fun markNotificationAsRead(notificationId: String)
    suspend fun markAllNotificationsAsRead()
}
