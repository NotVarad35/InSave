package com.insave

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Scoped MediaStore helper (Android 10+ / API 29+) that saves videos into Movies/<subfolder>.
 */
object MediaStoreHelper {

    private const val MIME_TYPE_VIDEO = "video/mp4"

    suspend fun saveVideoToGallery(
        context: Context,
        sourceFile: File,
        displayName: String
    ): Uri? = withContext(Dispatchers.IO) {
        if (!sourceFile.exists() || sourceFile.length() == 0L) return@withContext null

        val resolver = context.applicationContext.contentResolver
        val subfolder = SettingsPreferences.getSubfolder(context)
        val relativePath = "Movies/$subfolder"

        val values = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, MIME_TYPE_VIDEO)
            put(MediaStore.Video.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }

        val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext null

        try {
            val stream = resolver.openOutputStream(itemUri)
            if (stream == null) {
                resolver.delete(itemUri, null, null)
                return@withContext null
            }

            stream.use { output ->
                sourceFile.inputStream().use { input ->
                    input.copyTo(output)
                }
            }

            val publishValues = ContentValues().apply {
                put(MediaStore.Video.Media.IS_PENDING, 0)
            }
            val updatedRows = resolver.update(itemUri, publishValues, null, null)
            if (updatedRows <= 0) {
                resolver.delete(itemUri, null, null)
                return@withContext null
            }

            itemUri
        } catch (_: Exception) {
            runCatching { resolver.delete(itemUri, null, null) }
            null
        }
    }
}
