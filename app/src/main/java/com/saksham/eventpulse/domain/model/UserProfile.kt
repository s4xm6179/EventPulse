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
    val primaryCollegeId: String = "col_lpu",
    val primaryCollegeName: String = "Lovely Professional University",
    val universityId: String = "col_lpu",
    val universityName: String = "Lovely Professional University",
    val followedCollegeIds: List<String> = listOf("col_lpu"),
    val followedCollegeNames: List<String> = listOf("Lovely Professional University"),
    val department: String? = "Computer Science & Engineering",
    val interests: List<String> = listOf("Hackathons", "AI/ML", "Music Festivals", "Gaming", "Robotics"),
    val role: UserRole = UserRole.STUDENT,
    val followedClubIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
