package com.saksham.eventpulse.data.remote.api

import android.os.Build
import com.saksham.eventpulse.BuildConfig

object NetworkConfig {
    val DEFAULT_BASE_URL: String = BuildConfig.DEFAULT_BASE_URL
    var BASE_URL: String = DEFAULT_BASE_URL

    fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || "google_sdk" == Build.PRODUCT)
    }
}
