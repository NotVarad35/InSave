package com.instareeelsaver

import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

/**
 * Utility responsible for persisting completed video downloads into the device's public media store.
 */
object MediaStoreHelper {

    private const val MIME_TYPE_VIDEO = "video/mp4"

    suspend fun saveVideoToGallery(
        context: Context,
        sourceFile: File,
        displayName: String = "Instagram_${System.currentTimeMillis()}.mp4"
    ): Uri? = withContext(Dispatchers.IO) {
        if (!sourceFile.exists()) return@withContext null

        val subfolder = SettingsPreferences.getSubfolder(context)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveViaMediaStoreQ(
                context = context,
                sourceFile = sourceFile,
                displayName = displayName,
                subfolder = subfolder
            )
        } else {
            saveLegacy(
                context = context,
                sourceFile = sourceFile,
                displayName = displayName,
                subfolder = subfolder
            )
        }
    }

    private fun saveViaMediaStoreQ(
        context: Context,
        sourceFile: File,
        displayName: String,
        subfolder: String
    ): Uri? {
        val resolver = context.contentResolver
        val relativePath = "Movies/$subfolder"
        val contentValues = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Video.Media.MIME_TYPE, MIME_TYPE_VIDEO)
            put(MediaStore.Video.Media.RELATIVE_PATH, relativePath)
            put(MediaStore.Video.Media.IS_PENDING, 1)
        }

        val itemUri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return null

        try {
            resolver.openOutputStream(itemUri)?.use { outputStream ->
                FileInputStream(sourceFile).use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return null

            contentValues.clear()
            contentValues.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(itemUri, contentValues, null, null)
            return itemUri
        } catch (_: Exception) {
            resolver.delete(itemUri, null, null)
            return null
        }
    }

    private fun saveLegacy(
        context: Context,
        sourceFile: File,
        displayName: String,
        subfolder: String
    ): Uri? {
        val targetDir = File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
            subfolder
        )
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        val targetFile = File(targetDir, displayName)
        try {
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            }
            MediaScannerConnection.scanFile(
                context,
                arrayOf(targetFile.absolutePath),
                arrayOf(MIME_TYPE_VIDEO),
                null
            )
            return Uri.fromFile(targetFile)
        } catch (_: Exception) {
            if (targetFile.exists()) {
                targetFile.delete()
            }
            return null
        }
    }
}
