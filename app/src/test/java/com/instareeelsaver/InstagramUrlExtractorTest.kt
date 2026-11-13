package com.instareeelsaver

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Pure JUnit4 tests for InstagramUrlExtractor — no Android framework required.
 *
 * Test categories:
 *   A. Valid bare URLs  (reel / reels / p / tv)
 *   B. URLs embedded in caption text
 *   C. Invalid / non-Instagram input
 *   D. Edge cases (null, blank, partial URLs)
 */
class InstagramUrlExtractorTest {

    // -------------------------------------------------------------------------
    // A. Valid bare URLs
    // -------------------------------------------------------------------------

    @Test
    fun `returns reel URL unchanged`() {
        val input = "https://www.instagram.com/reel/ABC123def_-/"
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `returns reels URL unchanged`() {
        val input = "https://www.instagram.com/reels/XyZ789/"
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `returns post slash-p URL unchanged`() {
        val input = "https://www.instagram.com/p/CqR3T2xoABC/"
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `returns IGTV slash-tv URL unchanged`() {
        val input = "https://www.instagram.com/tv/BtR9pLmNopQ/"
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `accepts URL without www subdomain`() {
        val input = "https://instagram.com/reel/ABC123/"
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `accepts http scheme`() {
        val input = "http://www.instagram.com/p/ABC123/"
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    // -------------------------------------------------------------------------
    // B. URLs embedded inside caption text (Instagram share format)
    // -------------------------------------------------------------------------

    @Test
    fun `extracts URL from caption text before it`() {
        val url = "https://www.instagram.com/reel/ABC123/"
        val input = "Check out this amazing reel! $url"
        assertEquals(url, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `extracts URL from caption text after it`() {
        val url = "https://www.instagram.com/p/CqR3T2x/"
        val input = "$url — posted by @username on Instagram"
        assertEquals(url, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `extracts URL from multi-line Instagram share text`() {
        val url = "https://www.instagram.com/reel/Dz9aBcDeF/"
        val input = """
            @username on Instagram: "Some caption with emojis 🔥💯"
            $url
        """.trimIndent()
        assertEquals(url, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `extracts URL with trailing query params (tracking)`() {
        val input = "https://www.instagram.com/reel/ABC123/?igsh=abc123xyz"
        // Should return the full URL including query params
        assertEquals(input, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `extracts first URL when multiple URLs present`() {
        val first = "https://www.instagram.com/reel/FIRST1/"
        val second = "https://www.instagram.com/reel/SECOND2/"
        val input = "Look at $first and also $second"
        assertEquals(first, InstagramUrlExtractor.extract(input))
    }

    // -------------------------------------------------------------------------
    // C. Invalid / non-Instagram input
    // -------------------------------------------------------------------------

    @Test
    fun `returns null for non-Instagram URL`() {
        assertNull(InstagramUrlExtractor.extract("https://www.youtube.com/watch?v=abc123"))
    }

    @Test
    fun `returns null for Instagram profile URL (no content segment)`() {
        assertNull(InstagramUrlExtractor.extract("https://www.instagram.com/username/"))
    }

    @Test
    fun `returns null for Instagram stories URL`() {
        // Stories are explicitly out of scope per spec non-goals
        assertNull(InstagramUrlExtractor.extract("https://www.instagram.com/stories/username/123/"))
    }

    @Test
    fun `returns null for plain text with no URL`() {
        assertNull(InstagramUrlExtractor.extract("No link here, just text!"))
    }

    @Test
    fun `returns null for unrelated share text`() {
        assertNull(InstagramUrlExtractor.extract("Hey check this out on Twitter https://twitter.com/user/status/123"))
    }

    // -------------------------------------------------------------------------
    // D. Edge cases
    // -------------------------------------------------------------------------

    @Test
    fun `returns null for null input`() {
        assertNull(InstagramUrlExtractor.extract(null))
    }

    @Test
    fun `returns null for empty string`() {
        assertNull(InstagramUrlExtractor.extract(""))
    }

    @Test
    fun `returns null for blank string`() {
        assertNull(InstagramUrlExtractor.extract("   "))
    }

    @Test
    fun `returns null for incomplete Instagram URL missing short-code`() {
        assertNull(InstagramUrlExtractor.extract("https://www.instagram.com/reel/"))
    }
}
