package com.insave

import android.content.ComponentName
import android.content.Context
import android.os.Build
import com.nothing.ketchum.Common
import com.nothing.ketchum.Glyph
import com.nothing.ketchum.GlyphManager
import kotlinx.coroutines.delay

/**
 * Thread-safe Nothing Phone Glyph Interface controller. Safely no-ops on non-Nothing or pre-API-33 devices.
 */
class GlyphProgressHelper(private val context: Context) {

    private val lock = Any()

    @Volatile
    private var glyphManager: GlyphManager? = null

    @Volatile
    private var isSessionOpen: Boolean = false

    @Volatile
    private var pendingProgress: Int? = null

    private var callback: GlyphManager.Callback? = null

    fun init() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        runCatching {
            val cb = object : GlyphManager.Callback {
                override fun onServiceConnected(componentName: ComponentName?) {
                    synchronized(lock) {
                        val gm = glyphManager ?: return
                        runCatching {
                            registerCurrentDevice(gm)
                            gm.openSession()
                            isSessionOpen = true
                            pendingProgress?.let { percent ->
                                displayPercent(gm, percent)
                            }
                        }
                    }
                }

                override fun onServiceDisconnected(componentName: ComponentName?) {
                    synchronized(lock) {
                        isSessionOpen = false
                        runCatching { glyphManager?.closeSession() }
                    }
                }
            }

            synchronized(lock) {
                callback = cb
                val gm = GlyphManager.getInstance(context.applicationContext)
                glyphManager = gm
                gm.init(cb)
            }
        }
    }

    fun updateProgress(percent: Int) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val clamped = percent.coerceIn(0, 100)
        synchronized(lock) {
            pendingProgress = clamped
            val gm = glyphManager ?: return
            if (!isSessionOpen) return
            runCatching { displayPercent(gm, clamped) }
        }
    }

    suspend fun flashCompletion() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        val flashed = synchronized(lock) {
            val gm = glyphManager ?: return
            if (!isSessionOpen) return
            runCatching {
                val frame = gm.glyphFrameBuilder.buildChannelA().build()
                gm.toggle(frame)
            }.isSuccess
        }

        if (flashed) {
            delay(COMPLETION_FLASH_MS)
            synchronized(lock) {
                runCatching { glyphManager?.turnOff() }
            }
        }
    }

    fun release() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return

        synchronized(lock) {
            val gm = glyphManager
            if (isSessionOpen) {
                runCatching { gm?.turnOff() }
                runCatching { gm?.closeSession() }
            }
            runCatching { gm?.unInit() }
            isSessionOpen = false
            glyphManager = null
            callback = null
            pendingProgress = null
        }
    }

    private fun registerCurrentDevice(gm: GlyphManager) {
        when {
            Common.is23111() -> gm.register(Glyph.DEVICE_23111)
            Common.is23113() -> gm.register(Glyph.DEVICE_23113)
            Common.is22111() -> gm.register(Glyph.DEVICE_22111)
            Common.is20111() -> gm.register(Glyph.DEVICE_20111)
            else -> gm.register()
        }
    }

    private fun displayPercent(gm: GlyphManager, percent: Int) {
        val frame = gm.glyphFrameBuilder.buildChannelC().build()
        gm.displayProgress(frame, percent)
    }

    private companion object {
        const val COMPLETION_FLASH_MS = 350L
    }
}
