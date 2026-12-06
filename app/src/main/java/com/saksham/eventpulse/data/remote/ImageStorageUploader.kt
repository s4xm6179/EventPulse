package com.saksham.eventpulse.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.io.ByteArrayOutputStream

object ImageStorageUploader {

    suspend fun processAndUploadImage(context: Context, imageUriOrUrl: String, storagePath: String): String {
        val clean = imageUriOrUrl.trim()
        if (clean.isBlank()) return ""
        if (clean.startsWith("http://") || clean.startsWith("https://")) {
            return clean
        }

        return try {
            val uri = Uri.parse(clean)
            val compressedBytes = compressImageUri(context, uri) ?: return clean

            try {
                val storageRef = FirebaseStorage.getInstance().reference.child(storagePath)
                storageRef.putBytes(compressedBytes).await()
                val downloadUrl = storageRef.downloadUrl.await()
                downloadUrl.toString()
            } catch (_: Exception) {
                // Fallback for dev mode / uninitialized Storage bucket: Encode compressed bytes (~100KB) into Base64 data URI
                val base64 = Base64.encodeToString(compressedBytes, Base64.NO_WRAP)
                "data:image/jpeg;base64,$base64"
            }
        } catch (_: Exception) {
            clean
        }
    }

    private fun compressImageUri(context: Context, uri: Uri, maxDimension: Int = 1080, quality: Int = 75): ByteArray? {
        return try {
            val inputStream1 = context.contentResolver.openInputStream(uri) ?: return null
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream1, null, options)
            inputStream1.close()

            val width = options.outWidth
            val height = options.outHeight
            if (width <= 0 || height <= 0) return null

            var sampleSize = 1
            while (width / sampleSize > maxDimension || height / sampleSize > maxDimension) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }

            val inputStream2 = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(inputStream2, null, decodeOptions)
            inputStream2.close()

            if (bitmap == null) return null

            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
            val bytes = outputStream.toByteArray()
            bitmap.recycle()

            bytes
        } catch (_: Exception) {
            null
        }
    }
}
