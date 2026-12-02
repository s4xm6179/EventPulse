package com.saksham.eventpulse.data.remote.api

import com.saksham.eventpulse.data.remote.dto.ApiResponse
import com.saksham.eventpulse.data.remote.dto.CheckInRequestDto
import com.saksham.eventpulse.data.remote.dto.EventRegistrationDto
import com.saksham.eventpulse.data.remote.dto.RegisterEventBackendRequestDto
import com.saksham.eventpulse.data.remote.dto.RegisterEventRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface RegistrationApi {

    @POST("registrations/events/{eventId}/register")
    suspend fun registerForEventBackend(
        @Path("eventId") eventId: String,
        @Body request: RegisterEventBackendRequestDto
    ): Response<ApiResponse<EventRegistrationDto>>

    @POST("registrations/events/{eventId}/check-in")
    suspend fun checkInAttendeeBackend(
        @Path("eventId") eventId: String,
        @Body request: CheckInRequestDto
    ): Response<ApiResponse<EventRegistrationDto>>

    @POST("registrations/events/{eventId}/cancel")
    suspend fun cancelRegistrationBackend(
        @Path("eventId") eventId: String
    ): Response<ApiResponse<Unit>>

    @POST("registrations")
    suspend fun registerForEvent(
        @Body request: RegisterEventRequestDto
    ): Response<ApiResponse<EventRegistrationDto>>

    @GET("registrations/my")
    suspend fun getMyRegistrations(): Response<ApiResponse<List<EventRegistrationDto>>>

    @POST("registrations/cancel")
    suspend fun cancelRegistration(
        @Body request: RegisterEventRequestDto
    ): Response<ApiResponse<Unit>>

    @GET("registrations/event/{eventId}")
    suspend fun getEventAttendees(
        @Path("eventId") eventId: String
    ): Response<ApiResponse<List<EventRegistrationDto>>>

    @POST("registrations/check-in")
    suspend fun checkInAttendee(
        @Body request: CheckInRequestDto
    ): Response<ApiResponse<EventRegistrationDto>>
}
