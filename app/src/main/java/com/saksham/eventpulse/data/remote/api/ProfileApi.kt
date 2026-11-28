package com.saksham.eventpulse.data.remote.api

import com.saksham.eventpulse.data.remote.dto.ApiResponse
import com.saksham.eventpulse.data.remote.dto.ToggleSaveRequestDto
import com.saksham.eventpulse.data.remote.dto.ToggleSaveResponseDto
import com.saksham.eventpulse.data.remote.dto.UpdateProfileRequestDto
import com.saksham.eventpulse.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST

interface ProfileApi {

    @GET("profile")
    suspend fun getProfile(): Response<ApiResponse<UserDto>>

    @PUT("profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequestDto
    ): Response<ApiResponse<UserDto>>

    @POST("profile/saved")
    suspend fun toggleSaveEvent(
        @Body request: ToggleSaveRequestDto
    ): Response<ApiResponse<ToggleSaveResponseDto>>

    @GET("profile/saved")
    suspend fun getSavedEvents(): Response<ApiResponse<List<String>>>
}
