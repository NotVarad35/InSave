package com.instareeelsaver

import android.content.ComponentName
import android.content.Context
import com.nothing.ketchum.Common
import com.nothing.ketchum.Glyph
import com.nothing.ketchum.GlyphManager

/**
 * Manages Nothing Phone Glyph Interface lifecycle, binding, and channel progress display safely.
 */
class GlyphProgressHelper(private val context: Context) {

    private var glyphManager: GlyphManager? = null
    private var isSessionOpen: Boolean = false
    private var pendingProgress: Int? = null

    private val callback = object : GlyphManager.Callback {
        override fun onServiceConnected(componentName: ComponentName?) {
            runCatching {
                glyphManager?.let { gm ->
                    when {
                        Common.is23111() -> gm.register(Glyph.DEVICE_23111)
                        Common.is23113() -> gm.register(Glyph.DEVICE_23113)
                        Common.is22111() -> gm.register(Glyph.DEVICE_22111)
                        Common.is20111() -> gm.register(Glyph.DEVICE_20111)
                        else -> gm.register()
                    }
                    gm.openSession()
                    isSessionOpen = true
                    pendingProgress?.let { percent ->
                        displayPercent(gm, percent)
                    }
                }
            }
        }

        override fun onServiceDisconnected(componentName: ComponentName?) {
            isSessionOpen = false
            runCatching {
                glyphManager?.closeSession()
            }
        }
    }

    fun init() {
        runCatching {
            glyphManager = GlyphManager.getInstance(context.applicationContext)
            glyphManager?.init(callback)
        }
    }

    fun updateProgress(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        pendingProgress = clamped
        if (!isSessionOpen) return

        runCatching {
            glyphManager?.let { gm ->
                displayPercent(gm, clamped)
            }
        }
    }

    fun flashCompletion() {
        if (!isSessionOpen) return

        runCatching {
            glyphManager?.let { gm ->
                val frame = gm.glyphFrameBuilder.buildChannelA().build()
                gm.toggle(frame)
                Thread.sleep(350)
                gm.turnOff()
            }
        }
    }

    fun release() {
        runCatching {
            if (isSessionOpen) {
                glyphManager?.turnOff()
                glyphManager?.closeSession()
            }
        }
        runCatching {
            glyphManager?.unInit()
        }
        isSessionOpen = false
        glyphManager = null
        pendingProgress = null
    }

    private fun displayPercent(manager: GlyphManager, percent: Int) {
        val frame = manager.glyphFrameBuilder.buildChannelC().build()
        manager.displayProgress(frame, percent)
    }
}
