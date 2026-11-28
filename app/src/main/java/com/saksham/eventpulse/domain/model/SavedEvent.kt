package com.saksham.eventpulse.domain.model

data class SavedEvent(
    val id: String = "",
    val userId: String = "",
    val eventId: String = "",
    val savedAt: Long = System.currentTimeMillis()
)
