package com.saksham.eventpulse.domain.model

enum class RegistrationStatus {
    CONFIRMED,
    CANCELLED,
    WAITLISTED
}

data class EventRegistration(
    val id: String = "",
    val eventId: String = "",
    val userId: String = "",
    val studentName: String = "",
    val studentEmail: String = "",
    val registeredAt: Long = System.currentTimeMillis(),
    val ticketCode: String = "",
    val status: RegistrationStatus = RegistrationStatus.CONFIRMED,
    val checkedIn: Boolean = false,
    val checkedInAt: Long? = null,
    val formResponses: List<FormResponse> = emptyList()
)
