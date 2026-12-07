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
        // If already a public web HTTP/HTTPS URL (not data:image), return directly
        if ((clean.startsWith("http://") || clean.startsWith("https://")) && !clean.contains("data:image")) {
            return clean
        }

        return try {
            val bytesToUpload: ByteArray? = when {
                clean.startsWith("data:image") -> {
                    try {
                        val base64Data = clean.substringAfter(",")
                        Base64.decode(base64Data, Base64.DEFAULT)
                    } catch (_: Exception) {
                        null
                    }
                }
                clean.startsWith("content://") || clean.startsWith("file://") -> {
                    val uri = Uri.parse(clean)
                    compressUriToBytes(context, uri)
                }
                else -> null
            }

            if (bytesToUpload == null || bytesToUpload.isEmpty()) {
                return clean
            }

            // Attempt Firebase Storage Upload first to obtain a clean, public HTTPS URL accessible on all devices
            try {
                val storageRef = FirebaseStorage.getInstance().reference.child(storagePath)
                storageRef.putBytes(bytesToUpload).await()
                val downloadUrl = storageRef.downloadUrl.await()
                downloadUrl.toString()
            } catch (_: Exception) {
                // Fallback for offline dev mode or uninitialized Storage bucket: Encode compressed bytes (~80KB) into Base64 data URI
                if (clean.startsWith("data:image")) {
                    clean
                } else {
                    val base64 = Base64.encodeToString(bytesToUpload, Base64.NO_WRAP)
                    "data:image/jpeg;base64,$base64"
                }
            }
        } catch (_: Exception) {
            clean
        }
    }

    fun compressUriToBytes(context: Context, uri: Uri, maxDimension: Int = 1080, quality: Int = 75): ByteArray? {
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
