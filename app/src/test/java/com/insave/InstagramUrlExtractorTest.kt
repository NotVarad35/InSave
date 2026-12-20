package com.insave

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit tests for InstagramUrlExtractor URL matching, punctuation trimming, and shortcode extraction.
 */
class InstagramUrlExtractorTest {

    @Test
    fun `extracts standard reel URL`() {
        val url = "https://www.instagram.com/reel/ABC123def_-/"
        assertEquals(url, InstagramUrlExtractor.extract(url))
    }

    @Test
    fun `extracts reels post and tv URLs`() {
        assertEquals(
            "https://www.instagram.com/reels/XyZ789/",
            InstagramUrlExtractor.extract("https://www.instagram.com/reels/XyZ789/")
        )
        assertEquals(
            "https://www.instagram.com/p/CqR3T2xoABC/",
            InstagramUrlExtractor.extract("https://www.instagram.com/p/CqR3T2xoABC/")
        )
        assertEquals(
            "https://www.instagram.com/tv/BtR9pLmNopQ/",
            InstagramUrlExtractor.extract("https://www.instagram.com/tv/BtR9pLmNopQ/")
        )
    }

    @Test
    fun `accepts bare mobile and http Instagram URLs`() {
        assertEquals(
            "https://instagram.com/reel/ABC123/",
            InstagramUrlExtractor.extract("https://instagram.com/reel/ABC123/")
        )
        assertEquals(
            "https://m.instagram.com/reel/ABC123/",
            InstagramUrlExtractor.extract("https://m.instagram.com/reel/ABC123/")
        )
        assertEquals(
            "http://www.instagram.com/p/ABC123/",
            InstagramUrlExtractor.extract("http://www.instagram.com/p/ABC123/")
        )
    }

    @Test
    fun `strips trailing prose punctuation while keeping query params`() {
        assertEquals(
            "https://www.instagram.com/reel/ABC123/",
            InstagramUrlExtractor.extract("Watch this (https://www.instagram.com/reel/ABC123/).")
        )
        assertEquals(
            "https://www.instagram.com/reel/ABC123/?igsh=xyz123",
            InstagramUrlExtractor.extract("Check https://www.instagram.com/reel/ABC123/?igsh=xyz123, cool!")
        )
    }

    @Test
    fun `extracts first valid URL from multi-line caption`() {
        val first = "https://www.instagram.com/reel/FIRST1/"
        val second = "https://www.instagram.com/reel/SECOND2/"
        val input = "Caption with emoji\n$first\nAlso $second"
        assertEquals(first, InstagramUrlExtractor.extract(input))
    }

    @Test
    fun `returns null for invalid non-video or blank input`() {
        assertNull(InstagramUrlExtractor.extract("https://www.youtube.com/watch?v=abc"))
        assertNull(InstagramUrlExtractor.extract("https://www.instagram.com/username/"))
        assertNull(InstagramUrlExtractor.extract("https://www.instagram.com/stories/user/123/"))
        assertNull(InstagramUrlExtractor.extract("https://www.instagram.com/reel/"))
        assertNull(InstagramUrlExtractor.extract("plain text"))
        assertNull(InstagramUrlExtractor.extract("   "))
        assertNull(InstagramUrlExtractor.extract(null))
    }

    @Test
    fun `extracts clean shortcode without query parameters`() {
        assertEquals(
            "ABC123def",
            InstagramUrlExtractor.extractShortCode("https://www.instagram.com/reel/ABC123def/?igsh=xyz123")
        )
        assertEquals(
            "CqR3T2x",
            InstagramUrlExtractor.extractShortCode("https://instagram.com/p/CqR3T2x")
        )
        assertNull(InstagramUrlExtractor.extractShortCode("https://example.com/reel/123"))
        assertNull(InstagramUrlExtractor.extractShortCode(null))
    }
}
