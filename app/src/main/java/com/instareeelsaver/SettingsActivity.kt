package com.instareeelsaver

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Launcher activity providing a minimal user interface to customize the gallery download subfolder.
 */
class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val editSubfolder = findViewById<EditText>(R.id.editSubfolder)
        val textPreview = findViewById<TextView>(R.id.textPreview)
        val buttonSave = findViewById<Button>(R.id.buttonSave)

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
    }

    private fun updatePreview(textView: TextView, subfolder: String) {
        textView.text = getString(R.string.settings_storage_preview, subfolder)
    }
}
