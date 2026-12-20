package com.insave

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for FileNameSanitizer covering illegal chars, extensions, NA tokens, fallbacks, and subfolders.
 */
class FileNameSanitizerTest {

    @Test
    fun `replaces illegal filesystem characters with underscore`() {
        val raw = "Amazing/Reel:Best*Day?Ever<Cool>|Nice\"Photo.mp4"
        val expected = "Amazing_Reel_Best_Day_Ever_Cool__Nice_Photo.mp4"
        assertEquals(expected, FileNameSanitizer.sanitizeFileName(raw))
    }

    @Test
    fun `replaces newlines and tabs with space`() {
        val raw = "First\nSecond\r\nThird\tFourth.mp4"
        val expected = "First Second Third Fourth.mp4"
        assertEquals(expected, FileNameSanitizer.sanitizeFileName(raw))
    }

    @Test
    fun `strips uppercase and lowercase mp4 suffix before trimming`() {
        assertEquals(
            "InSave_ABC123.mp4",
            FileNameSanitizer.sanitizeFileName(rawName = "   .mp4", fallbackId = "ABC123")
        )
        assertEquals(
            "InSave_ABC123.mp4",
            FileNameSanitizer.sanitizeFileName(rawName = "___.MP4", fallbackId = "ABC123")
        )
        assertEquals(
            "CoolReel.mp4",
            FileNameSanitizer.sanitizeFileName(rawName = "CoolReel.MP4")
        )
    }

    @Test
    fun `cleans NA metadata placeholders from filename`() {
        assertEquals(
            "creator.mp4",
            FileNameSanitizer.sanitizeFileName(rawName = "NA-creator.mp4")
        )
        assertEquals(
            "Title.mp4",
            FileNameSanitizer.sanitizeFileName(rawName = "Title-NA.mp4")
        )
        assertEquals(
            "ABC123-creator.mp4",
            FileNameSanitizer.sanitizeFileName(
                rawName = "NA-NA.mp4",
                fallbackId = "ABC123",
                fallbackUploader = "creator"
            )
        )
    }

    @Test
    fun `falls back cleanly when title is blank or only illegal characters`() {
        assertEquals(
            "C123456-john_doe.mp4",
            FileNameSanitizer.sanitizeFileName(
                rawName = "   /\\:*?\"<>|   ",
                fallbackId = "C123456",
                fallbackUploader = "john_doe"
            )
        )
        assertEquals(
            "InSave_XYZ789.mp4",
            FileNameSanitizer.sanitizeFileName(
                rawName = null,
                fallbackId = "XYZ789",
                fallbackUploader = "NA"
            )
        )
    }

    @Test
    fun `appends mp4 extension when missing`() {
        assertEquals("MyReel-creator.mp4", FileNameSanitizer.sanitizeFileName("MyReel-creator"))
    }

    @Test
    fun `sanitizes subfolder and prevents traversal`() {
        assertEquals("ReelsCollection", FileNameSanitizer.sanitizeSubfolder("/\\ReelsCollection///"))
        assertEquals("MyReels2026Folder", FileNameSanitizer.sanitizeSubfolder("My:Reels*2026?Folder"))
        assertEquals("Safe", FileNameSanitizer.sanitizeSubfolder("../Safe/.."))
        assertEquals("InSave", FileNameSanitizer.sanitizeSubfolder(null))
        assertEquals("InSave", FileNameSanitizer.sanitizeSubfolder("   "))
        assertEquals("InSave", FileNameSanitizer.sanitizeSubfolder("////\\\\.."))
    }
}
