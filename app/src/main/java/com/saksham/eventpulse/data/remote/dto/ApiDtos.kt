package com.saksham.eventpulse.data.remote.dto

data class ApiResponse<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null
)

data class AuthDataDto(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String
)

data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val universityId: String? = null,
    val universityName: String? = null,
    val department: String? = null,
    val role: String = "STUDENT",
    val avatarUrl: String? = null
)

data class RegisterRequestDto(
    val fullName: String,
    val email: String,
    val password: String,
    val universityName: String? = null,
    val department: String? = null,
    val role: String = "STUDENT"
)

data class LoginRequestDto(
    val email: String,
    val password: String
)

data class RefreshTokenRequestDto(
    val refreshToken: String
)

data class UniversityDto(
    val id: String,
    val name: String,
    val domain: String? = null,
    val logoUrl: String? = null,
    val isVerified: Boolean = true
)

data class UniversityRequestDto(
    val universityName: String,
    val domain: String? = null
)

data class EventDto(
    val id: String,
    val title: String,
    val description: String,
    val posterUrl: String,
    val category: String,
    val organizerId: String,
    val universityId: String,
    val venue: String,
    val startTime: String,
    val endTime: String,
    val capacity: Int? = null,
    val registrationCount: Int = 0,
    val price: Double = 0.0,
    val visibility: String = "COLLEGE_ONLY",
    val status: String = "PUBLISHED",
    val isFeatured: Boolean = false,
    val requirements: List<String> = emptyList(),
    val rules: String = "",
    val organizer: OrganizerDto? = null,
    val university: UniversityDto? = null
)

data class OrganizerDto(
    val id: String,
    val fullName: String,
    val avatarUrl: String? = null
)

data class CreateEventRequestDto(
    val title: String,
    val description: String,
    val posterUrl: String,
    val category: String,
    val venue: String,
    val startTime: String,
    val endTime: String,
    val capacity: Int? = null,
    val price: Double = 0.0,
    val visibility: String = "COLLEGE_ONLY",
    val requirements: List<String> = emptyList(),
    val rules: String = ""
)

data class EventRegistrationDto(
    val id: String,
    val eventId: String,
    val userId: String,
    val ticketCode: String,
    val status: String = "CONFIRMED",
    val checkedIn: Boolean = false,
    val checkedInAt: String? = null,
    val registeredAt: String,
    val event: EventDto? = null,
    val user: UserDto? = null
)

data class RegisterEventRequestDto(
    val eventId: String
)

data class CheckInRequestDto(
    val ticketCode: String
)

data class UpdateProfileRequestDto(
    val fullName: String? = null,
    val universityName: String? = null,
    val department: String? = null
)

data class ToggleSaveRequestDto(
    val eventId: String
)

data class ToggleSaveResponseDto(
    val isSaved: Boolean
)
