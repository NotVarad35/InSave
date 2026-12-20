package com.insave

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests for ShareIntentParser validating action, MIME types, and extra text extraction.
 */
class ShareIntentParserTest {

    @Test
    fun `accepts standard plain text share intent`() {
        val result = ShareIntentParser.extractUrl(
            action = ShareIntentParser.ACTION_SEND,
            mimeType = "text/plain",
            extraText = "Check this reel https://www.instagram.com/reel/C123456789/ on IG"
        )
        assertEquals("https://www.instagram.com/reel/C123456789/", result)
    }

    @Test
    fun `accepts text plain mime type with charset parameter`() {
        val result = ShareIntentParser.extractUrl(
            action = ShareIntentParser.ACTION_SEND,
            mimeType = "text/plain; charset=utf-8",
            extraText = "https://www.instagram.com/reel/ABC999/"
        )
        assertEquals("https://www.instagram.com/reel/ABC999/", result)
    }

    @Test
    fun `rejects wrong action or mime type or null extra`() {
        assertNull(
            ShareIntentParser.extractUrl(
                action = "android.intent.action.VIEW",
                mimeType = "text/plain",
                extraText = "https://www.instagram.com/reel/ABC999/"
            )
        )
        assertNull(
            ShareIntentParser.extractUrl(
                action = ShareIntentParser.ACTION_SEND,
                mimeType = "image/jpeg",
                extraText = "https://www.instagram.com/reel/ABC999/"
            )
        )
        assertNull(
            ShareIntentParser.extractUrl(
                action = ShareIntentParser.ACTION_SEND,
                mimeType = "text/plain",
                extraText = null
            )
        )
    }
}
