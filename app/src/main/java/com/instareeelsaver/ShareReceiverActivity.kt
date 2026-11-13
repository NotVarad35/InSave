package com.instareeelsaver

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf

/**
 * Zero-UI share-sheet receiver.
 *
 * Theme.NoDisplay (set in AndroidManifest.xml) means no window is ever drawn.
 * This Activity must call finish() before onResume() to satisfy the NoDisplay contract.
 *
 * Flow:
 *   1. Extract URL from Intent.EXTRA_TEXT via InstagramUrlExtractor.
 *   2. Show a Toast (the only permitted UI feedback per spec).
 *   3. Enqueue DownloadWorker via WorkManager with the extracted URL.
 *   4. finish() — control returns to Instagram instantly.
 */
class ShareReceiverActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = extractUrlFromIntent(intent)

        if (url != null) {
            Toast.makeText(this, getString(R.string.toast_downloading), Toast.LENGTH_SHORT).show()
            enqueueDownload(url)
        } else {
            Toast.makeText(this, getString(R.string.toast_invalid_link), Toast.LENGTH_SHORT).show()
        }

        finish()
    }

    private fun enqueueDownload(url: String) {
        val workRequest = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(workDataOf(DownloadWorker.KEY_URL to url))
            .build()
        WorkManager.getInstance(applicationContext).enqueue(workRequest)
    }

    /**
     * Pulls the Instagram URL from an ACTION_SEND / text-plain Intent.
     * Returns null if the intent type is wrong or no valid URL is found.
     */
    internal fun extractUrlFromIntent(intent: Intent?): String? {
        if (intent?.action != Intent.ACTION_SEND) return null
        if (intent.type != "text/plain") return null
        val rawText = intent.getStringExtra(Intent.EXTRA_TEXT)
        return InstagramUrlExtractor.extract(rawText)
    }
}
