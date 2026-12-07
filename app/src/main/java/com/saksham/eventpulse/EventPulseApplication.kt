package com.saksham.eventpulse

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.google.firebase.FirebaseApp
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import java.io.IOException

class EventPulseApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        try {
            FirebaseApp.initializeApp(this)
        } catch (_: Exception) {
            // Safe fallback if Firebase is already initialized via ContentProvider
        }
    }

    override fun newImageLoader(): ImageLoader {
        val safeOkHttpClient = OkHttpClient.Builder()
            .followRedirects(true)
            .followSslRedirects(true)
            .addInterceptor(Interceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 10; Mobile) Gecko/120.0 Firefox/120.0")
                    .build()
                try {
                    chain.proceed(request)
                } catch (e: IOException) {
                    throw e
                } catch (e: Throwable) {
                    throw IOException("Safe image load failure: ${e.localizedMessage}", e)
                }
            })
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(safeOkHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizePercent(0.02)
                    .build()
            }
            .respectCacheHeaders(false)
            .build()
    }
}
