package com.saksham.eventpulse.data.remote

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.InputStream

object ImageStorageUploader {

    suspend fun processAndUploadImage(context: Context, imageUriOrUrl: String, storagePath: String): String {
        val clean = imageUriOrUrl.trim()
        if (clean.isBlank()) return ""
        if (clean.startsWith("http://") || clean.startsWith("https://") || clean.startsWith("data:image")) {
            return clean
        }

        return try {
            val uri = Uri.parse(clean)
            val storageRef = FirebaseStorage.getInstance().reference.child(storagePath)

            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            if (inputStream != null) {
                val bytes = inputStream.readBytes()
                inputStream.close()

                storageRef.putBytes(bytes).await()
                val downloadUrl = storageRef.downloadUrl.await()
                downloadUrl.toString()
            } else {
                clean
            }
        } catch (e: Exception) {
            // Fallback for offline dev testing: Encode local image bytes into universal base64 data URI so all devices & accounts can render it
            try {
                val uri = Uri.parse(clean)
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val bytes = inputStream.readBytes()
                    inputStream.close()
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    "data:image/jpeg;base64,$base64"
                } else {
                    clean
                }
            } catch (_: Exception) {
                clean
            }
        }
    }
}
