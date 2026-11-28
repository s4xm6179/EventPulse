package com.saksham.eventpulse.domain.model

enum class UserRole {
    STUDENT,
    ORGANIZER,
    ADMIN
}

data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val universityId: String = "",
    val universityName: String = "",
    val department: String? = "Computer Science",
    val interests: List<String> = listOf("Hackathons", "AI/ML", "Music Festivals", "Gaming", "Robotics"),
    val role: UserRole = UserRole.STUDENT,
    val followedClubIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
