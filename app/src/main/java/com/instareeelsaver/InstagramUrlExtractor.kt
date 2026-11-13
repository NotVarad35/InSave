package com.instareeelsaver

/**
 * Pure extraction helper — no Android dependencies, fully unit-testable with plain JUnit.
 *
 * Responsibility: given a raw string (which may be an Instagram caption with an embedded URL,
 * a bare URL, or completely unrelated text), return the first valid Instagram content URL or null.
 *
 * Supported path segments: /reel/, /reels/, /p/, /tv/
 */
object InstagramUrlExtractor {

    /**
     * Regex that finds the first Instagram content URL inside any string.
     * - Matches http and https.
     * - Accepts optional "www." subdomain.
     * - Anchors the content-type path segment to reel|reels|p|tv.
     * - Captures the short-code (alphanumeric + underscore + hyphen).
     * - Stops at whitespace or end of string; trailing slashes and query params are included
     *   but not required (yt-dlp resolves tracking params fine on its own).
     */
    private val URL_REGEX = Regex(
        """https?://(www\.)?instagram\.com/(reel|reels|p|tv)/([\w\-]+)[^\s]*"""
    )

    /**
     * Returns the first Instagram content URL found in [rawText], or null if none exists.
     *
     * @param rawText the full text from Intent.EXTRA_TEXT — may contain captions, emojis,
     *                tracking suffixes, or be null.
     */
    fun extract(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null
        return URL_REGEX.find(rawText)?.value
    }
}
