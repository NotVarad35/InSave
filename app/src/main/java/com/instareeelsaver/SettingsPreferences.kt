package com.instareeelsaver

import android.content.Context
import android.content.SharedPreferences

/**
 * Storage helper for persisting and retrieving user preferences such as the download subfolder name.
 */
object SettingsPreferences {

    private const val PREFS_NAME = "insta_reel_saver_prefs"
    private const val KEY_SUBFOLDER = "pref_download_subfolder"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /**
     * Returns the sanitized download subfolder name, defaulting to "InstaReelSaver".
     */
    fun getSubfolder(context: Context): String {
        val raw = getPrefs(context).getString(KEY_SUBFOLDER, FileNameSanitizer.DEFAULT_FOLDER)
        return FileNameSanitizer.sanitizeSubfolder(raw)
    }

    /**
     * Persists the custom download subfolder name after sanitizing it.
     */
    fun setSubfolder(context: Context, subfolder: String) {
        val clean = FileNameSanitizer.sanitizeSubfolder(subfolder)
        getPrefs(context).edit().putString(KEY_SUBFOLDER, clean).apply()
    }
}
