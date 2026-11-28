package com.saksham.eventpulse.data.remote.api

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    private var authToken: String? = null

    fun setAuthToken(token: String?) {
        authToken = token
    }

    fun getAuthToken(): String? = authToken

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()

        if (!authToken.isNullOrEmpty()) {
            builder.header("Authorization", "Bearer $authToken")
        }

        chain.proceed(builder.build())
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(NetworkConfig.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val universityApi: UniversityApi = retrofit.create(UniversityApi::class.java)
    val eventApi: EventApi = retrofit.create(EventApi::class.java)
    val registrationApi: RegistrationApi = retrofit.create(RegistrationApi::class.java)
    val profileApi: ProfileApi = retrofit.create(ProfileApi::class.java)
}
