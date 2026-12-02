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
    val id: String = "",
    val eventId: String = "",
    val userId: String = "",
    val ticketCode: String = "",
    val status: String = "CONFIRMED",
    val checkedIn: Boolean = false,
    val checkedInAt: String? = null,
    val registeredAt: String = "",
    val event: EventDto? = null,
    val user: UserDto? = null
)

data class FormResponseDto(
    val fieldId: String = "",
    val fieldTitle: String = "",
    val value: String = ""
)

data class RegisterEventBackendRequestDto(
    val formResponses: List<FormResponseDto> = emptyList()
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

fun parseIsoToEpochMillis(isoString: String): Long {
    if (isoString.isBlank()) return System.currentTimeMillis()
    return try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            java.time.Instant.parse(isoString).toEpochMilli()
        } else {
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.parse(isoString)?.time ?: System.currentTimeMillis()
        }
    } catch (e: Exception) {
        try {
            java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
                timeZone = java.util.TimeZone.getTimeZone("UTC")
            }.parse(isoString)?.time ?: System.currentTimeMillis()
        } catch (e2: Exception) {
            System.currentTimeMillis()
        }
    }
}

fun mapCategory(categoryString: String): com.saksham.eventpulse.domain.model.EventCategory {
    return try {
        com.saksham.eventpulse.domain.model.EventCategory.valueOf(categoryString.uppercase())
    } catch (e: Exception) {
        com.saksham.eventpulse.domain.model.EventCategory.OTHER
    }
}

fun mapStatus(statusString: String): com.saksham.eventpulse.domain.model.EventStatus {
    return try {
        com.saksham.eventpulse.domain.model.EventStatus.valueOf(statusString.uppercase())
    } catch (e: Exception) {
        com.saksham.eventpulse.domain.model.EventStatus.PUBLISHED
    }
}

fun mapRole(roleString: String): com.saksham.eventpulse.domain.model.UserRole {
    return when (roleString.uppercase()) {
        "EVENT_ORGANIZER", "ORGANIZER" -> com.saksham.eventpulse.domain.model.UserRole.ORGANIZER
        "SUPER_ADMIN", "UNIVERSITY_ADMIN", "ADMIN" -> com.saksham.eventpulse.domain.model.UserRole.ADMIN
        else -> com.saksham.eventpulse.domain.model.UserRole.STUDENT
    }
}

fun EventDto.toDomain(): com.saksham.eventpulse.domain.model.Event {
    return com.saksham.eventpulse.domain.model.Event(
        id = id,
        title = title,
        description = description,
        posterUrl = posterUrl,
        category = mapCategory(category),
        organizerId = organizerId,
        organizerName = organizer?.fullName ?: "Campus Organizer",
        universityId = universityId,
        universityName = university?.name ?: "University",
        venue = venue,
        startTime = parseIsoToEpochMillis(startTime),
        endTime = parseIsoToEpochMillis(endTime),
        capacity = capacity,
        registrationCount = registrationCount,
        price = price,
        requirements = requirements,
        rules = rules,
        status = mapStatus(status),
        isFeatured = isFeatured
    )
}

fun UserDto.toDomain(): com.saksham.eventpulse.domain.model.UserProfile {
    return com.saksham.eventpulse.domain.model.UserProfile(
        uid = id,
        fullName = fullName,
        email = email,
        photoUrl = avatarUrl,
        universityId = universityId ?: "",
        universityName = universityName ?: "",
        department = department ?: "Computer Science",
        role = mapRole(role)
    )
}

fun mapRegistrationStatus(statusString: String): com.saksham.eventpulse.domain.model.RegistrationStatus {
    return try {
        com.saksham.eventpulse.domain.model.RegistrationStatus.valueOf(statusString.uppercase())
    } catch (e: Exception) {
        com.saksham.eventpulse.domain.model.RegistrationStatus.CONFIRMED
    }
}

fun EventRegistrationDto.toDomain(): com.saksham.eventpulse.domain.model.EventRegistration {
    return com.saksham.eventpulse.domain.model.EventRegistration(
        id = id,
        eventId = eventId,
        userId = userId,
        studentName = user?.fullName ?: "",
        studentEmail = user?.email ?: "",
        registeredAt = parseIsoToEpochMillis(registeredAt),
        ticketCode = ticketCode,
        status = mapRegistrationStatus(status),
        checkedIn = checkedIn,
        checkedInAt = checkedInAt?.let { parseIsoToEpochMillis(it) }
    )
}

data class NotificationDto(
    val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: String = "GENERAL",
    val eventId: String? = null,
    val isRead: Boolean = false,
    val createdAt: String
)

fun NotificationDto.toDomain(): com.saksham.eventpulse.domain.model.AppNotification {
    val notifType = try {
        com.saksham.eventpulse.domain.model.NotificationType.valueOf(type.uppercase())
    } catch (e: Exception) {
        com.saksham.eventpulse.domain.model.NotificationType.GENERAL
    }
    return com.saksham.eventpulse.domain.model.AppNotification(
        id = id,
        userId = userId,
        title = title,
        message = message,
        type = notifType,
        eventId = eventId,
        isRead = isRead,
        createdAt = parseIsoToEpochMillis(createdAt)
    )
}

fun <T> parseApiError(response: retrofit2.Response<ApiResponse<T>>): String {
    return try {
        val errorJson = response.errorBody()?.string()
        if (!errorJson.isNullOrBlank()) {
            val jsonObject = org.json.JSONObject(errorJson)
            jsonObject.optString("message", "An unexpected error occurred.")
        } else {
            "Request failed (${response.code()})"
        }
    } catch (e: Exception) {
        response.message().ifBlank { "Request failed (${response.code()})" }
    }
}
