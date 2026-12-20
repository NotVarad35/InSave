package com.insave

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Minimal launcher screen for configuring the download folder, granting notification permission,
 * updating the on-device yt-dlp extractor, and inspecting the most recent download error.
 */
class SettingsActivity : AppCompatActivity() {

    private sealed class UpdateOutcome {
        data class Success(val statusName: String) : UpdateOutcome()
        data class Failure(val reason: String) : UpdateOutcome()
    }

    private lateinit var layoutLastError: LinearLayout
    private lateinit var textLastError: TextView

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Permission outcome is non-blocking; downloads still save to gallery.
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        requestNotificationPermissionIfNeeded()

        val editSubfolder = findViewById<EditText>(R.id.editSubfolder)
        val textPreview = findViewById<TextView>(R.id.textPreview)
        val buttonSave = findViewById<Button>(R.id.buttonSave)
        val buttonUpdateExtractor = findViewById<Button>(R.id.buttonUpdateExtractor)
        val buttonCopyError = findViewById<Button>(R.id.buttonCopyError)
        val buttonClearError = findViewById<Button>(R.id.buttonClearError)
        layoutLastError = findViewById(R.id.layoutLastError)
        textLastError = findViewById(R.id.textLastError)

        val currentSubfolder = SettingsPreferences.getSubfolder(this)
        editSubfolder.setText(currentSubfolder)
        updatePreview(textPreview, currentSubfolder)

        buttonSave.setOnClickListener {
            val sanitized = FileNameSanitizer.sanitizeSubfolder(editSubfolder.text.toString())
            SettingsPreferences.setSubfolder(this, sanitized)
            editSubfolder.setText(sanitized)
            updatePreview(textPreview, sanitized)
            Toast.makeText(this, getString(R.string.settings_saved_toast), Toast.LENGTH_SHORT).show()
        }

        buttonUpdateExtractor.setOnClickListener {
            updateExtractor(buttonUpdateExtractor)
        }

        buttonCopyError.setOnClickListener {
            val errorText = SettingsPreferences.getLastError(this) ?: return@setOnClickListener
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText("InSave Error", errorText))
            Toast.makeText(this, getString(R.string.toast_error_copied), Toast.LENGTH_SHORT).show()
        }

        buttonClearError.setOnClickListener {
            SettingsPreferences.clearLastError(this)
            refreshLastError()
        }

        refreshLastError()
    }

    override fun onResume() {
        super.onResume()
        refreshLastError()
    }

    private fun refreshLastError() {
        val lastError = SettingsPreferences.getLastError(this)
        if (lastError != null) {
            layoutLastError.visibility = View.VISIBLE
            textLastError.text = lastError
        } else {
            layoutLastError.visibility = View.GONE
            textLastError.text = ""
        }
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

        lifecycleScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                val initStatus = EngineInitializer.ensureInitialized(applicationContext)
                if (!initStatus.youtubeDlReady) {
                    return@withContext UpdateOutcome.Failure(
                        initStatus.errorMessage ?: "Engine init failed"
                    )
                }

                try {
                    val status = YoutubeDL.getInstance().updateYoutubeDL(
                        applicationContext,
                        YoutubeDL.UpdateChannel.STABLE
                    )
                    UpdateOutcome.Success(status?.name ?: "UNKNOWN")
                } catch (e: Exception) {
                    UpdateOutcome.Failure(e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName)
                }
            }

            button.isEnabled = true
            when (outcome) {
                is UpdateOutcome.Success -> Toast.makeText(
                    this@SettingsActivity,
                    getString(R.string.extractor_update_success, outcome.statusName),
                    Toast.LENGTH_SHORT
                ).show()

                is UpdateOutcome.Failure -> {
                    SettingsPreferences.setLastError(applicationContext, "yt-dlp update failed: ${outcome.reason}")
                    refreshLastError()
                    Toast.makeText(
                        this@SettingsActivity,
                        getString(R.string.extractor_update_failed, outcome.reason.take(80)),
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun updatePreview(textView: TextView, subfolder: String) {
        textView.text = getString(R.string.settings_storage_preview, subfolder)
    }
}
