package com.saksham.eventpulse.domain.model

enum class EventCategory(val displayName: String, val iconName: String) {
    ALL("All", "Apps"),
    TECHNOLOGY("Tech & AI", "Computer"),
    WORKSHOP("Workshops", "Build"),
    CULTURAL("Cultural", "TheaterComedy"),
    MUSIC("Music", "MusicNote"),
    SPORTS("Sports", "SportsSoccer"),
    BUSINESS("Business", "BusinessCenter"),
    GAMING("Gaming", "SportsEsports"),
    ACADEMIC("Academic", "School"),
    CAREER("Career", "Work"),
    COMMUNITY("Community", "Group"),
    OTHER("Other", "MoreHoriz")
}

enum class EventStatus {
    DRAFT,
    PENDING_APPROVAL,
    PUBLISHED,
    CANCELLED,
    COMPLETED
}

data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val posterUrl: String = "",
    val category: EventCategory = EventCategory.OTHER,
    val organizerId: String = "",
    val organizerName: String = "",
    val organizerLogoUrl: String? = null,
    val clubId: String? = null,
    val universityId: String = "col_tech_uni",
    val universityName: String = "Tech University",
    val venue: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val startTime: Long = 0L,
    val endTime: Long = 0L,
    val registrationDeadline: Long? = null,
    val capacity: Int? = null,
    val registrationCount: Int = 0,
    val price: Double = 0.0,
    val currency: String = "INR",
    val tags: List<String> = emptyList(),
    val requirements: List<String> = emptyList(),
    val rules: String = "",
    val status: EventStatus = EventStatus.PUBLISHED,
    val isFeatured: Boolean = false,
    val customFormFields: List<FormField> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isFree: Boolean get() = price <= 0.0
    val isFull: Boolean get() = capacity != null && registrationCount >= capacity
    val seatsRemaining: Int? get() = capacity?.let { (it - registrationCount).coerceAtLeast(0) }
}
