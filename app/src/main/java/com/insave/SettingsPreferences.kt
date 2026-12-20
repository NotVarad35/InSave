package com.insave

import android.content.Context
import android.content.SharedPreferences

/**
 * Persists user-configurable download folder and the most recent download error message.
 */
object SettingsPreferences {

    private const val PREFS_NAME = "insave_prefs"
    private const val KEY_SUBFOLDER = "pref_download_subfolder"
    private const val KEY_LAST_ERROR = "pref_last_error"

    private fun getPrefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSubfolder(context: Context): String {
        val raw = getPrefs(context).getString(KEY_SUBFOLDER, FileNameSanitizer.DEFAULT_FOLDER)
        return FileNameSanitizer.sanitizeSubfolder(raw)
    }

    fun setSubfolder(context: Context, subfolder: String) {
        val clean = FileNameSanitizer.sanitizeSubfolder(subfolder)
        getPrefs(context).edit().putString(KEY_SUBFOLDER, clean).apply()
    }

    fun getLastError(context: Context): String? =
        getPrefs(context).getString(KEY_LAST_ERROR, null)?.takeIf { it.isNotBlank() }

    fun setLastError(context: Context, error: String) {
        getPrefs(context).edit().putString(KEY_LAST_ERROR, error).apply()
    }

    fun clearLastError(context: Context) {
        getPrefs(context).edit().remove(KEY_LAST_ERROR).apply()
    }
}
