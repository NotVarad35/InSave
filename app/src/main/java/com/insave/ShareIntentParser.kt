package com.insave

/**
 * Pure Kotlin parser for incoming share intents so intent validation is unit-testable on the JVM.
 */
object ShareIntentParser {

    const val ACTION_SEND = "android.intent.action.SEND"
    private const val MIME_TEXT_PLAIN = "text/plain"

    /**
     * Validates an incoming share intent's action and MIME type, returning the extracted URL or null.
     */
    fun extractUrl(
        action: String?,
        mimeType: String?,
        extraText: String?
    ): String? {
        if (action != ACTION_SEND) return null
        val isPlainText = mimeType?.trim()?.startsWith(MIME_TEXT_PLAIN, ignoreCase = true) == true
        if (!isPlainText) return null
        return InstagramUrlExtractor.extract(extraText)
    }
}
