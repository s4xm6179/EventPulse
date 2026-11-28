package com.saksham.eventpulse.domain.model

enum class NotificationType {
    GENERAL,
    EVENT_REMINDER,
    REGISTRATION,
    EVENT_UPDATE,
    EVENT_CANCELLED,
    CLUB_ANNOUNCEMENT,
    WAITLIST_UPDATE
}

data class AppNotification(
    val id: String = "",
    val userId: String = "",
    val title: String = "",
    val message: String = "",
    val type: NotificationType = NotificationType.GENERAL,
    val eventId: String? = null,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
