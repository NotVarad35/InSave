package com.instareeelsaver

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Background worker executing on-device yt-dlp extraction in a Foreground Service and saving to MediaStore.
 */
class DownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val targetUrl = inputData.getString(KEY_URL) ?: return@withContext Result.failure()

        ensureEnginesInitialized()

        val glyphHelper = GlyphProgressHelper(applicationContext).apply { init() }

        setForeground(createForegroundInfo(progressText = applicationContext.getString(R.string.notification_downloading)))

        val tempDir = File(applicationContext.cacheDir, "temp_reels").apply {
            if (!exists()) mkdirs()
        }
        val outputTemplate = File(tempDir, "%(title).50B-%(uploader,uploader_id)s.%(ext)s").absolutePath

        val request = YoutubeDLRequest(targetUrl).apply {
            addOption("-f", "bestvideo+bestaudio/best")
            addOption("--merge-output-format", "mp4")
            addOption("-o", outputTemplate)
        }

        try {
            YoutubeDL.getInstance().execute(request) { progress, _, _ ->
                if (progress > 0) {
                    val percent = progress.toInt().coerceIn(0, 100)
                    glyphHelper.updateProgress(percent)
                    setForegroundAsync(
                        createForegroundInfo(
                            progressText = "${applicationContext.getString(R.string.notification_downloading)} $percent%",
                            progressPercent = percent,
                            isIndeterminate = false
                        )
                    )
                }
            }

            val downloadedFile = tempDir.listFiles { file ->
                file.isFile && file.extension.equals("mp4", ignoreCase = true)
            }?.maxByOrNull { it.lastModified() }

            if (downloadedFile != null && downloadedFile.exists()) {
                val fallbackShortCode = targetUrl.trimEnd('/').substringAfterLast('/')
                val sanitizedName = FileNameSanitizer.sanitizeFileName(
                    rawName = downloadedFile.name,
                    fallbackId = fallbackShortCode
                )
                val savedUri = MediaStoreHelper.saveVideoToGallery(
                    context = applicationContext,
                    sourceFile = downloadedFile,
                    displayName = sanitizedName
                )
                downloadedFile.delete()

                if (savedUri != null) {
                    glyphHelper.flashCompletion()
                    showCompletionNotification(success = true)
                    Result.success()
                } else {
                    showCompletionNotification(success = false)
                    Result.failure()
                }
            } else {
                showCompletionNotification(success = false)
                Result.failure()
            }
        } catch (_: Exception) {
            showCompletionNotification(success = false)
            Result.failure()
        } finally {
            glyphHelper.release()
            tempDir.deleteRecursively()
        }
    }

    private fun ensureEnginesInitialized() {
        try {
            YoutubeDL.getInstance().init(applicationContext)
            FFmpeg.getInstance().init(applicationContext)
        } catch (_: Exception) {
            // No-op if already initialized
        }
    }

    private fun createForegroundInfo(
        progressText: String,
        progressPercent: Int = 0,
        isIndeterminate: Boolean = true
    ): ForegroundInfo {
        val notification = NotificationCompat.Builder(applicationContext, InstaReelSaverApp.CHANNEL_ID)
            .setContentTitle(applicationContext.getString(R.string.app_name))
            .setContentText(progressText)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .setProgress(100, progressPercent, isIndeterminate)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    private fun showCompletionNotification(success: Boolean) {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val text = if (success) {
            applicationContext.getString(R.string.notification_success)
        } else {
            applicationContext.getString(R.string.notification_failure)
        }
        val notification = NotificationCompat.Builder(applicationContext, InstaReelSaverApp.CHANNEL_ID)
            .setContentTitle(applicationContext.getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()
        manager?.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val KEY_URL = "extra_download_url"
        private const val NOTIFICATION_ID = 1001
    }
}
