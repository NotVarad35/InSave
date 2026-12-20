package com.insave

import android.content.Context
import com.yausername.ffmpeg.FFmpeg
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Thread-safe lazy initializer for youtubedl-android and FFmpeg, always executed on Dispatchers.IO.
 */
object EngineInitializer {

    data class EngineStatus(
        val youtubeDlReady: Boolean,
        val ffmpegReady: Boolean,
        val errorMessage: String? = null
    )

    private val initMutex = Mutex()

    @Volatile
    private var youtubeDlInitialized = false

    @Volatile
    private var ffmpegInitialized = false

    suspend fun ensureInitialized(context: Context): EngineStatus = withContext(Dispatchers.IO) {
        initMutex.withLock {
            val appContext = context.applicationContext
            if (!youtubeDlInitialized) {
                try {
                    YoutubeDL.getInstance().init(appContext)
                    youtubeDlInitialized = true
                } catch (e: Exception) {
                    return@withLock EngineStatus(
                        youtubeDlReady = false,
                        ffmpegReady = false,
                        errorMessage = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
                    )
                }
            }

            if (!ffmpegInitialized) {
                runCatching {
                    FFmpeg.getInstance().init(appContext)
                    ffmpegInitialized = true
                }
            }

            EngineStatus(
                youtubeDlReady = youtubeDlInitialized,
                ffmpegReady = ffmpegInitialized
            )
        }
    }
}
