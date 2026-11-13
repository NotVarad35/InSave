package com.instareeelsaver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests verifying ShareReceiver URL handling logic.
 */
class ShareReceiverActivityTest {

    @Test
    fun `extracts valid Instagram Reel URL`() {
        val raw = "Check out this reel https://www.instagram.com/reel/C123456789/ on IG"
        val extracted = InstagramUrlExtractor.extract(raw)
        assertEquals("https://www.instagram.com/reel/C123456789/", extracted)
    }

    @Test
    fun `returns null for non-Instagram URL`() {
        val raw = "https://youtube.com/watch?v=12345"
        val extracted = InstagramUrlExtractor.extract(raw)
        assertNull(extracted)
    }

    @Test
    fun `returns null for null extra text`() {
        val extracted = InstagramUrlExtractor.extract(null)
        assertNull(extracted)
    }
}
