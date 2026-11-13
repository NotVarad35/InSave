package com.instareeelsaver

import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Unit tests for FileNameSanitizer verifying illegal characters, newlines, fallback names, and folder sanitization.
 */
class FileNameSanitizerTest {

    // -------------------------------------------------------------------------
    // Filename Sanitization Tests
    // -------------------------------------------------------------------------

    @Test
    fun `replaces illegal filesystem characters with underscore`() {
        val raw = "Amazing/Reel:Best*Day?Ever<Cool>|Nice\"Photo.mp4"
        val expected = "Amazing_Reel_Best_Day_Ever_Cool__Nice_Photo.mp4"
        assertEquals(expected, FileNameSanitizer.sanitizeFileName(raw))
    }

    @Test
    fun `replaces newlines and tabs with space`() {
        val raw = "First Line\nSecond Line\r\nThird Line\tTab.mp4"
        val expected = "First Line Second Line Third Line Tab.mp4"
        assertEquals(expected, FileNameSanitizer.sanitizeFileName(raw))
    }

    @Test
    fun `appends mp4 extension if not present`() {
        val raw = "MyCoolReel-creator"
        val expected = "MyCoolReel-creator.mp4"
        assertEquals(expected, FileNameSanitizer.sanitizeFileName(raw))
    }

    @Test
    fun `falls back to id and uploader when title is blank or only illegal characters`() {
        val raw = "   /\\:*?\"<>|   "
        val expected = "C123456-john_doe.mp4"
        assertEquals(
            expected,
            FileNameSanitizer.sanitizeFileName(
                rawName = raw,
                fallbackId = "C123456",
                fallbackUploader = "john_doe"
            )
        )
    }

    @Test
    fun `falls back to Instagram_id when uploader is missing and title is null`() {
        val expected = "Instagram_XYZ789.mp4"
        assertEquals(
            expected,
            FileNameSanitizer.sanitizeFileName(
                rawName = null,
                fallbackId = "XYZ789",
                fallbackUploader = null
            )
        )
    }

    // -------------------------------------------------------------------------
    // Subfolder Sanitization Tests
    // -------------------------------------------------------------------------

    @Test
    fun `strips leading and trailing slashes and backslashes from folder name`() {
        val input = "/\\ReelsCollection///"
        val expected = "ReelsCollection"
        assertEquals(expected, FileNameSanitizer.sanitizeSubfolder(input))
    }

    @Test
    fun `removes illegal directory characters from folder name`() {
        val input = "My:Reels*2026?Folder"
        val expected = "MyReels2026Folder"
        assertEquals(expected, FileNameSanitizer.sanitizeSubfolder(input))
    }

    @Test
    fun `returns default folder when input is null`() {
        assertEquals("InstaReelSaver", FileNameSanitizer.sanitizeSubfolder(null))
    }

    @Test
    fun `returns default folder when input is blank`() {
        assertEquals("InstaReelSaver", FileNameSanitizer.sanitizeSubfolder("   "))
    }

    @Test
    fun `returns default folder when input contains only slashes`() {
        assertEquals("InstaReelSaver", FileNameSanitizer.sanitizeSubfolder("////\\\\"))
    }
}
