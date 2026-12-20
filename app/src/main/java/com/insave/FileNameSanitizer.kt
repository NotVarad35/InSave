package com.insave

/**
 * Pure Kotlin utility for sanitizing filenames and MediaStore subfolder names.
 */
object FileNameSanitizer {

    const val DEFAULT_FOLDER = "InSave"
    private const val EXTENSION_MP4 = ".mp4"
    private const val MAX_BASE_NAME_LENGTH = 120

    private val ILLEGAL_CHARS_REGEX = Regex("""[/\\:*?"<>|]""")
    private val WHITESPACE_AND_NEWLINES_REGEX = Regex("""[\r\n\t]+""")
    private val NA_SEGMENT_REGEX = Regex("""(^|(?<=-))NA(?=-|$)""")
    private val REPEATED_HYPHENS_REGEX = Regex("""-{2,}""")
    private val MP4_SUFFIX_REGEX = Regex("""\.mp4$""", RegexOption.IGNORE_CASE)

    /**
     * Sanitizes a raw filename, removing illegal characters and redundant extension/NA tokens,
     * falling back to [fallbackId]-[fallbackUploader].mp4 when nothing usable remains.
     */
    fun sanitizeFileName(
        rawName: String?,
        fallbackId: String? = null,
        fallbackUploader: String? = null
    ): String {
        val withoutExt = rawName
            ?.trim()
            ?.replace(MP4_SUFFIX_REGEX, "")
            .orEmpty()

        val normalized = withoutExt
            .replace(WHITESPACE_AND_NEWLINES_REGEX, " ")
            .replace(ILLEGAL_CHARS_REGEX, "_")
            .replace(NA_SEGMENT_REGEX, "-")
            .replace(REPEATED_HYPHENS_REGEX, "-")
            .trim()
            .trim('.', '_', '-', ' ')
            .take(MAX_BASE_NAME_LENGTH)
            .trimEnd('.', '_', '-', ' ')

        val resolved = if (normalized.isNotBlank()) {
            normalized
        } else {
            buildFallbackName(fallbackId = fallbackId, fallbackUploader = fallbackUploader)
        }

        return "$resolved$EXTENSION_MP4"
    }

    /**
     * Sanitizes a target subfolder name under Movies/, preventing path traversal and blank names.
     */
    fun sanitizeSubfolder(rawSubfolder: String?): String {
        if (rawSubfolder.isNullOrBlank()) return DEFAULT_FOLDER

        val cleaned = rawSubfolder
            .replace("..", "")
            .replace(ILLEGAL_CHARS_REGEX, "")
            .replace(WHITESPACE_AND_NEWLINES_REGEX, " ")
            .trim('/', '\\', '.', ' ')

        return cleaned.ifBlank { DEFAULT_FOLDER }
    }

    private fun buildFallbackName(
        fallbackId: String?,
        fallbackUploader: String?
    ): String {
        val safeId = fallbackId
            ?.replace(ILLEGAL_CHARS_REGEX, "_")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: System.currentTimeMillis().toString()

        val safeUploader = fallbackUploader
            ?.replace(ILLEGAL_CHARS_REGEX, "_")
            ?.trim()
            ?.takeIf { it.isNotBlank() && !it.equals("NA", ignoreCase = true) }

        return if (safeUploader != null) "$safeId-$safeUploader" else "InSave_$safeId"
    }
}
