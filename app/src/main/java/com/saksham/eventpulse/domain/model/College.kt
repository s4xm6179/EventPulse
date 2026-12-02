package com.saksham.eventpulse.domain.model

data class College(
    val id: String = "",
    val name: String = "",
    val shortName: String = "",
    val country: String = "Global",
    val logoUrl: String? = null,
    val isVerified: Boolean = true,
    val aliases: List<String> = emptyList(),
    val location: String = "Global",
    val website: String? = null,
    val emailDomains: List<String> = emptyList(),
    val isActive: Boolean = true
)
