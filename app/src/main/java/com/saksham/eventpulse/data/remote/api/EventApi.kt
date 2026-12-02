package com.saksham.eventpulse.data.remote.api

import com.saksham.eventpulse.data.remote.dto.ApiResponse
import com.saksham.eventpulse.data.remote.dto.CreateEventRequestDto
import com.saksham.eventpulse.data.remote.dto.EventDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface EventApi {

    @GET("events")
    suspend fun getEvents(
        @Query("universityName") universityName: String? = null,
        @Query("category") category: String? = null,
        @Query("query") query: String? = null,
        @Query("isFeatured") isFeatured: Boolean? = null
    ): Response<ApiResponse<List<EventDto>>>

    @GET("events/{id}")
    suspend fun getEventById(
        @Path("id") id: String
    ): Response<ApiResponse<EventDto>>

    @POST("events")
    suspend fun createEvent(
        @Body request: CreateEventRequestDto
    ): Response<ApiResponse<EventDto>>

    @PUT("events/{id}")
    suspend fun updateEvent(
        @Path("id") id: String,
        @Body request: CreateEventRequestDto
    ): Response<ApiResponse<EventDto>>

    @DELETE("events/{id}")
    suspend fun deleteEvent(
        @Path("id") id: String
    ): Response<ApiResponse<Unit>>
}
