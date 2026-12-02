package com.saksham.eventpulse.data.remote.api

import com.saksham.eventpulse.BuildConfig
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    @Volatile
    private var authToken: String? = null

    @Volatile
    private var serverBaseUrl: String = BuildConfig.DEFAULT_BASE_URL

    fun setAuthToken(token: String?) {
        authToken = token?.trim()
    }

    fun getAuthToken(): String? = authToken

    fun setServerUrl(url: String?) {
        if (!BuildConfig.ENABLE_DEV_SERVER_CONFIG) return

        val cleanUrl = url?.trim()
        if (!cleanUrl.isNullOrEmpty()) {
            val formatted = if (cleanUrl.endsWith("/")) cleanUrl else "$cleanUrl/"
            serverBaseUrl = formatted
            NetworkConfig.BASE_URL = formatted
        }
    }

    fun getServerUrl(): String = serverBaseUrl

    fun getFriendlyNetworkErrorMessage(): String {
        val currentUrl = getServerUrl()
        return if (!NetworkConfig.isEmulator() && currentUrl.contains("10.0.2.2")) {
            "Physical Device Notice: '10.0.2.2' is an emulator address. Please go to Profile -> App Settings -> Backend Server URL and enter your PC's local LAN IP (e.g. http://192.168.x.x:5000/api/v1/)."
        } else {
            "Backend server unavailable ($currentUrl). Please verify the server is running."
        }
    }

    // Dynamic Host Selection Interceptor (Active only in Debug builds)
    private val hostSelectionInterceptor = Interceptor { chain ->
        var request = chain.request()
        if (BuildConfig.ENABLE_DEV_SERVER_CONFIG) {
            val currentBaseUrl = serverBaseUrl
            val newHttpUrl = currentBaseUrl.toHttpUrlOrNull()
            if (newHttpUrl != null) {
                val oldUrl = request.url
                val newUrlBuilder = oldUrl.newBuilder()
                    .scheme(newHttpUrl.scheme)
                    .host(newHttpUrl.host)
                    .port(newHttpUrl.port)

                val newPathPrefixSegments = newHttpUrl.pathSegments.filter { it.isNotEmpty() }
                if (newPathPrefixSegments.isNotEmpty()) {
                    val oldPathSegments = oldUrl.pathSegments
                    val defaultPrefixSegments = listOf("api", "v1")
                    val subPathSegments = if (oldPathSegments.take(defaultPrefixSegments.size) == defaultPrefixSegments) {
                        oldPathSegments.drop(defaultPrefixSegments.size)
                    } else {
                        oldPathSegments
                    }
                    val fullSegments = newPathPrefixSegments + subPathSegments
                    newUrlBuilder.encodedPath("/")
                    for (segment in fullSegments) {
                        newUrlBuilder.addPathSegment(segment)
                    }
                }

                request = request.newBuilder().url(newUrlBuilder.build()).build()
            }
        }
        chain.proceed(request)
    }

    // Auth Bearer Token Interceptor
    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder()

        val token = authToken
        if (!token.isNullOrEmpty()) {
            builder.header("Authorization", "Bearer $token")
        }

        chain.proceed(builder.build())
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(hostSelectionInterceptor)
        .addInterceptor(authInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.DEFAULT_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val universityApi: UniversityApi = retrofit.create(UniversityApi::class.java)
    val eventApi: EventApi = retrofit.create(EventApi::class.java)
    val registrationApi: RegistrationApi = retrofit.create(RegistrationApi::class.java)
    val profileApi: ProfileApi = retrofit.create(ProfileApi::class.java)
    val notificationApi: NotificationApi = retrofit.create(NotificationApi::class.java)
}
