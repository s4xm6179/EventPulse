package com.saksham.eventpulse.domain.model

data class Club(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val logoUrl: String = "",
    val coverUrl: String? = null,
    val category: String = "Technology",
    val universityId: String = "univ_01",
    val followerCount: Int = 0,
    val isVerified: Boolean = true
)
