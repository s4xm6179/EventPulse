package com.saksham.eventpulse.domain.model

enum class AffiliationStatus {
    PENDING,
    APPROVED,
    REJECTED
}

data class OrganizerAffiliation(
    val id: String = "",
    val organizerUid: String = "",
    val collegeId: String = "",
    val collegeName: String = "",
    val status: AffiliationStatus = AffiliationStatus.PENDING,
    val requestedAt: Long = System.currentTimeMillis(),
    val approvedAt: Long? = null,
    val approvedBy: String? = null
)
