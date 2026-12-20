package com.insave

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf

/**
 * Zero-UI share-sheet receiver using platform Activity with Theme.NoDisplay.
 */
class ShareReceiverActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = ShareIntentParser.extractUrl(
            action = intent?.action,
            mimeType = intent?.type,
            extraText = intent?.getStringExtra(Intent.EXTRA_TEXT)
        )

        if (url != null) {
            val enqueued = enqueueDownload(url)
            val messageRes = if (enqueued) R.string.toast_downloading else R.string.toast_enqueue_failed
            Toast.makeText(this, getString(messageRes), Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, getString(R.string.toast_invalid_link), Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    private fun enqueueDownload(url: String): Boolean {
        return runCatching {
            val request = OneTimeWorkRequestBuilder<DownloadWorker>()
                .setInputData(workDataOf(DownloadWorker.KEY_URL to url))
                .build()
            WorkManager.getInstance(applicationContext).enqueue(request)
        }.isSuccess
    }
}
