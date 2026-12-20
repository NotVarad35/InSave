package com.insave

import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Background worker that executes on-device yt-dlp downloads inside an isolated temp directory,
 * reports throttled progress and Nothing Glyph feedback, saves to MediaStore, and persists real errors.
 */
class DownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val notificationId: Int = (id.hashCode() and 0x7FFFFFFF).coerceAtLeast(1)
    private val notificationManager: NotificationManager? =
        appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val targetUrl = inputData.getString(KEY_URL)?.takeIf { it.isNotBlank() }
            ?: return@withContext failWith(applicationContext.getString(R.string.error_unknown))

        trySetForeground(
            buildProgressNotification(
                text = applicationContext.getString(R.string.notification_downloading),
                progressPercent = 0,
                isIndeterminate = true
            )
        )

        val engineStatus = EngineInitializer.ensureInitialized(applicationContext)
        if (!engineStatus.youtubeDlReady) {
            return@withContext failWith(
                "Engine init failed: ${engineStatus.errorMessage ?: "unknown"}"
            )
        }

        val tempDir = File(applicationContext.cacheDir, "downloads/$id").apply {
            deleteRecursively()
            mkdirs()
        }
        val glyphHelper = GlyphProgressHelper(applicationContext).apply { init() }

        try {
            val outputFile = executeWithFallback(
                url = targetUrl,
                tempDir = tempDir,
                ffmpegReady = engineStatus.ffmpegReady,
                glyphHelper = glyphHelper
            )

            updateNotification(
                text = applicationContext.getString(R.string.notification_saving),
                progressPercent = 100,
                isIndeterminate = true
            )

            val shortCode = InstagramUrlExtractor.extractShortCode(targetUrl)
            val sanitizedName = FileNameSanitizer.sanitizeFileName(
                rawName = outputFile.name,
                fallbackId = shortCode
            )

            val savedUri = MediaStoreHelper.saveVideoToGallery(
                context = applicationContext,
                sourceFile = outputFile,
                displayName = sanitizedName
            )
            if (savedUri == null) {
                return@withContext failWith(applicationContext.getString(R.string.error_mediastore))
            }

            SettingsPreferences.clearLastError(applicationContext)
            glyphHelper.flashCompletion()
            showCompletionNotification(
                text = applicationContext.getString(R.string.notification_success)
            )
            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val message = cleanErrorMessage(e.message ?: e.javaClass.simpleName)
            failWith(message)
        } finally {
            glyphHelper.release()
            tempDir.deleteRecursively()
        }
    }

    private fun executeWithFallback(
        url: String,
        tempDir: File,
        ffmpegReady: Boolean,
        glyphHelper: GlyphProgressHelper
    ): File {
        val strategies = if (ffmpegReady) {
            listOf(FORMAT_BEST_MERGED, FORMAT_SINGLE_MP4)
        } else {
            listOf(FORMAT_SINGLE_MP4)
        }

        var lastError: Exception? = null
        for ((index, format) in strategies.withIndex()) {
            if (index > 0) {
                tempDir.deleteRecursively()
                tempDir.mkdirs()
            }

            try {
                runYtDlp(
                    url = url,
                    tempDir = tempDir,
                    formatSelector = format,
                    mergeToMp4 = ffmpegReady && format == FORMAT_BEST_MERGED,
                    glyphHelper = glyphHelper
                )
                val videoFile = findDownloadedVideo(tempDir)
                if (videoFile != null) return videoFile
                lastError = IllegalStateException(applicationContext.getString(R.string.error_no_video))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                lastError = e
            }
        }

        throw lastError ?: IllegalStateException(applicationContext.getString(R.string.error_unknown))
    }

    private fun runYtDlp(
        url: String,
        tempDir: File,
        formatSelector: String,
        mergeToMp4: Boolean,
        glyphHelper: GlyphProgressHelper
    ) {
        val outputTemplate = File(tempDir, OUTPUT_TEMPLATE).absolutePath
        val request = YoutubeDLRequest(url).apply {
            addOption("--no-playlist")
            addOption("-f", formatSelector)
            if (mergeToMp4) {
                addOption("--merge-output-format", "mp4")
            }
            addOption("-o", outputTemplate)
        }

        var lastPercent = -1
        var lastUpdateMs = 0L

        YoutubeDL.getInstance().execute(request) { progress, _, line ->
            val resolvedProgress = if (progress > 0f) {
                progress
            } else {
                parsePercentFromLine(line) ?: return@execute
            }
            val percent = resolvedProgress.toInt().coerceIn(0, 100)
            glyphHelper.updateProgress(percent)

            val now = SystemClock.elapsedRealtime()
            val shouldUpdateNotification = percent == 100 ||
                percent - lastPercent >= PROGRESS_STEP_PERCENT ||
                now - lastUpdateMs >= PROGRESS_MIN_INTERVAL_MS

            if (shouldUpdateNotification) {
                lastPercent = percent
                lastUpdateMs = now
                updateNotification(
                    text = applicationContext.getString(R.string.notification_downloading_percent, percent),
                    progressPercent = percent,
                    isIndeterminate = false
                )
            }
        }
    }

    private fun findDownloadedVideo(tempDir: File): File? {
        return tempDir.listFiles { file ->
            file.isFile &&
                file.length() > 0L &&
                file.extension.equals("mp4", ignoreCase = true)
        }?.maxByOrNull { it.lastModified() }
    }

    private suspend fun trySetForeground(notification: android.app.Notification) {
        val foregroundInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(
                notificationId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            ForegroundInfo(notificationId, notification)
        }
        runCatching { setForeground(foregroundInfo) }
    }

    private fun buildProgressNotification(
        text: String,
        progressPercent: Int,
        isIndeterminate: Boolean
    ): android.app.Notification {
        return NotificationCompat.Builder(applicationContext, InSaveApp.CHANNEL_ID)
            .setContentTitle(applicationContext.getString(R.string.app_name))
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_stat_download)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progressPercent, isIndeterminate)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification(
        text: String,
        progressPercent: Int,
        isIndeterminate: Boolean
    ) {
        val notification = buildProgressNotification(
            text = text,
            progressPercent = progressPercent,
            isIndeterminate = isIndeterminate
        )
        runCatching { notificationManager?.notify(notificationId, notification) }
    }

    private fun showCompletionNotification(text: String) {
        val notification = NotificationCompat.Builder(applicationContext, InSaveApp.CHANNEL_ID)
            .setContentTitle(applicationContext.getString(R.string.app_name))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setSmallIcon(R.drawable.ic_stat_download)
            .setAutoCancel(true)
            .setOngoing(false)
            .build()
        runCatching { notificationManager?.notify(notificationId, notification) }
    }

    private fun failWith(reason: String): Result {
        SettingsPreferences.setLastError(applicationContext, reason)
        val lines = reason.lineSequence().map { it.trim() }.filter { it.isNotBlank() }.toList()
        val shortReason = (lines.firstOrNull { it.startsWith("ERROR:", ignoreCase = true) }
            ?: lines.lastOrNull()
            ?: applicationContext.getString(R.string.error_unknown))
            .take(MAX_NOTIFICATION_ERROR_LENGTH)
        showCompletionNotification(
            text = applicationContext.getString(R.string.notification_failure, shortReason)
        )
        return Result.failure()
    }

    private fun parsePercentFromLine(line: String?): Float? {
        if (line.isNullOrBlank()) return null
        val value = LINE_PERCENT_REGEX.find(line)?.groupValues?.getOrNull(1)?.toFloatOrNull() ?: return null
        return value.takeIf { it in 1f..100f }
    }

    private fun cleanErrorMessage(raw: String): String {
        val stripped = ANSI_ESCAPE_REGEX.replace(raw, "").trim()
        return stripped.ifBlank { applicationContext.getString(R.string.error_unknown) }
    }

    companion object {
        const val KEY_URL = "extra_download_url"
        private const val FORMAT_BEST_MERGED = "bestvideo+bestaudio/best"
        private const val FORMAT_SINGLE_MP4 = "best[ext=mp4]/best"
        private const val OUTPUT_TEMPLATE = "%(title).50B-%(uploader,uploader_id)s.%(ext)s"
        private const val PROGRESS_STEP_PERCENT = 5
        private const val PROGRESS_MIN_INTERVAL_MS = 500L
        private const val MAX_NOTIFICATION_ERROR_LENGTH = 140
        private val ANSI_ESCAPE_REGEX = Regex("""\u001B\[[0-9;]*[A-Za-z]""")
        private val LINE_PERCENT_REGEX = Regex("""(\d{1,3}(?:\.\d+)?)%""")
    }
}
