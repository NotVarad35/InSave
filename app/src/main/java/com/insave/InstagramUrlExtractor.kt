package com.insave

/**
 * Pure Kotlin helper that extracts Instagram video URLs and shortcodes from raw shared text.
 */
object InstagramUrlExtractor {

    private val URL_REGEX = Regex(
        """https?://((www|m)\.)?instagram\.com/(reel|reels|p|tv)/([\w\-]+)[^\s]*""",
        RegexOption.IGNORE_CASE
    )

    private val SHORTCODE_REGEX = Regex(
        """instagram\.com/(reel|reels|p|tv)/([\w\-]+)""",
        RegexOption.IGNORE_CASE
    )

    private val TRAILING_PUNCTUATION = charArrayOf('.', ',', ')', ']', '>', '!', ';', ':', '"', '\'')

    /**
     * Returns the first Instagram content URL found in [rawText], or null if none exists.
     */
    fun extract(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null
        val match = URL_REGEX.find(rawText)?.value ?: return null
        return match.trimEnd(*TRAILING_PUNCTUATION).takeIf { it.isNotBlank() }
    }

    /**
     * Returns the Instagram shortcode (ignoring query params and fragments), or null if unavailable.
     */
    fun extractShortCode(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return SHORTCODE_REGEX.find(url)?.groupValues?.getOrNull(2)?.takeIf { it.isNotBlank() }
    }
}
