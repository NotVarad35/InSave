package com.instareeelsaver

/**
 * Pure Kotlin utility for sanitizing filenames and destination folder names to prevent filesystem and MediaStore errors.
 */
object FileNameSanitizer {

    const val DEFAULT_FOLDER = "InstaReelSaver"
    private const val EXTENSION_MP4 = ".mp4"
    private val ILLEGAL_CHARS_REGEX = Regex("""[/\\:*?"<>|]""")
    private val WHITESPACE_AND_NEWLINES_REGEX = Regex("""[\r\n\t]+""")

    /**
     * Sanitizes a file name string by:
     * - Replacing newlines and carriage returns with spaces.
     * - Replacing illegal path characters (/ \ : * ? " < > |) with an underscore.
     * - Trimming leading/trailing whitespace, dots, and hyphens.
     * - Falling back to [fallbackId]-[fallbackUploader].mp4 if empty.
     * - Ensuring the returned filename ends with .mp4.
     */
    fun sanitizeFileName(
        rawName: String?,
        fallbackId: String? = null,
        fallbackUploader: String? = null
    ): String {
        val baseName = if (rawName != null) {
            val withoutNewlines = rawName.replace(WHITESPACE_AND_NEWLINES_REGEX, " ")
            val stripped = withoutNewlines.replace(ILLEGAL_CHARS_REGEX, "_")
            stripped.trim().trim('.', '_', '-')
        } else {
            ""
        }

        val cleanNameWithoutExt = baseName.removeSuffix(EXTENSION_MP4).trim()

        val resolvedName = if (cleanNameWithoutExt.isNotBlank()) {
            cleanNameWithoutExt
        } else {
            buildFallbackName(fallbackId = fallbackId, fallbackUploader = fallbackUploader)
        }

        return if (resolvedName.endsWith(EXTENSION_MP4, ignoreCase = true)) {
            resolvedName
        } else {
            "$resolvedName$EXTENSION_MP4"
        }
    }

    /**
     * Sanitizes a custom subfolder name:
     * - Strips leading and trailing slashes and backslashes.
     * - Removes illegal directory characters.
     * - Falls back to [DEFAULT_FOLDER] if blank.
     */
    fun sanitizeSubfolder(rawSubfolder: String?): String {
        if (rawSubfolder.isNullOrBlank()) return DEFAULT_FOLDER

        val stripped = rawSubfolder
            .replace(ILLEGAL_CHARS_REGEX, "")
            .replace(WHITESPACE_AND_NEWLINES_REGEX, " ")
            .trim('/', '\\', ' ')

        return if (stripped.isNotBlank()) stripped else DEFAULT_FOLDER
    }

    private fun buildFallbackName(
        fallbackId: String?,
        fallbackUploader: String?
    ): String {
        val id = fallbackId?.trim()?.takeIf { it.isNotBlank() } ?: System.currentTimeMillis().toString()
        val uploader = fallbackUploader?.trim()?.takeIf { it.isNotBlank() }

        return if (uploader != null) {
            "$id-$uploader"
        } else {
            "Instagram_$id"
        }
    }
}
