package com.saksham.eventpulse.data.remote.api

import com.saksham.eventpulse.data.remote.dto.ApiResponse
import com.saksham.eventpulse.data.remote.dto.UniversityDto
import com.saksham.eventpulse.data.remote.dto.UniversityRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface UniversityApi {

    @GET("universities")
    suspend fun getUniversities(
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<UniversityDto>>>

    @POST("universities/request")
    suspend fun requestUniversityAddition(
        @Body request: UniversityRequestDto
    ): Response<ApiResponse<Any>>
}
