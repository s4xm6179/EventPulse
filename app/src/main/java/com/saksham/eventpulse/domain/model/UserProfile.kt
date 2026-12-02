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
    val primaryCollegeId: String = "col_tech_uni",
    val primaryCollegeName: String = "Tech University",
    val universityId: String = "col_tech_uni",
    val universityName: String = "Tech University",
    val followedCollegeIds: List<String> = listOf("col_tech_uni"),
    val followedCollegeNames: List<String> = listOf("Tech University"),
    val department: String? = "Computer Science",
    val interests: List<String> = listOf("Hackathons", "AI/ML", "Music Festivals", "Gaming", "Robotics"),
    val role: UserRole = UserRole.STUDENT,
    val followedClubIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
