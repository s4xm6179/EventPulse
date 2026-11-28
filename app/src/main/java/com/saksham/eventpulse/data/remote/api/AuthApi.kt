package com.saksham.eventpulse.data.remote.api

import com.saksham.eventpulse.data.remote.dto.ApiResponse
import com.saksham.eventpulse.data.remote.dto.AuthDataDto
import com.saksham.eventpulse.data.remote.dto.LoginRequestDto
import com.saksham.eventpulse.data.remote.dto.RefreshTokenRequestDto
import com.saksham.eventpulse.data.remote.dto.RegisterRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): Response<ApiResponse<AuthDataDto>>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): Response<ApiResponse<AuthDataDto>>

    @POST("auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequestDto
    ): Response<ApiResponse<Map<String, String>>>

    @POST("auth/logout")
    suspend fun logout(
        @Body request: RefreshTokenRequestDto
    ): Response<ApiResponse<Unit>>
}
