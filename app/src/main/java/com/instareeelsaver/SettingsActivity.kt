package com.instareeelsaver

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Launcher activity providing a minimal user interface to customize the gallery download subfolder,
 * request notification permissions, and trigger on-device yt-dlp extractor updates.
 */
class SettingsActivity : AppCompatActivity(), CoroutineScope by MainScope() {

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permission result handled without blocking UI
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        requestNotificationPermissionIfNeeded()

        val editSubfolder = findViewById<EditText>(R.id.editSubfolder)
        val textPreview = findViewById<TextView>(R.id.textPreview)
        val buttonSave = findViewById<Button>(R.id.buttonSave)
        val buttonUpdateExtractor = findViewById<Button>(R.id.buttonUpdateExtractor)

        val currentSubfolder = SettingsPreferences.getSubfolder(this)
        editSubfolder.setText(currentSubfolder)
        updatePreview(textPreview, currentSubfolder)

        buttonSave.setOnClickListener {
            val rawInput = editSubfolder.text.toString()
            val sanitized = FileNameSanitizer.sanitizeSubfolder(rawInput)
            SettingsPreferences.setSubfolder(this, sanitized)
            editSubfolder.setText(sanitized)
            updatePreview(textPreview, sanitized)
            Toast.makeText(this, getString(R.string.settings_saved_toast), Toast.LENGTH_SHORT).show()
        }

        buttonUpdateExtractor.setOnClickListener {
            updateExtractor(buttonUpdateExtractor)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        cancel()
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun updateExtractor(button: Button) {
        button.isEnabled = false
        Toast.makeText(this, getString(R.string.extractor_updating), Toast.LENGTH_SHORT).show()

        launch {
            val status = withContext(Dispatchers.IO) {
                try {
                    YoutubeDL.getInstance().updateYoutubeDL(
                        applicationContext,
                        YoutubeDL.UpdateChannel.STABLE
                    )
                } catch (_: Exception) {
                    null
                }
            }
            button.isEnabled = true
            if (status != null) {
                Toast.makeText(
                    this@SettingsActivity,
                    getString(R.string.extractor_update_success, status.name),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Toast.makeText(
                    this@SettingsActivity,
                    getString(R.string.extractor_update_failed),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updatePreview(textView: TextView, subfolder: String) {
        textView.text = getString(R.string.settings_storage_preview, subfolder)
    }
}
