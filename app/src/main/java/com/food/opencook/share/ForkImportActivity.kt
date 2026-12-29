/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.share

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.IntentCompat
import androidx.lifecycle.lifecycleScope
import com.food.opencook.MainActivity
import com.food.opencook.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Target of "Share" and "Open with" for JSON, Markdown and ZIP files. Reads the file while
 * the sending app's permission is valid, then brings up the app.
 */
@AndroidEntryPoint
class ForkImportActivity : ComponentActivity() {

    @Inject lateinit var bus: ForkImportBus

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ask = intent.action == Intent.ACTION_VIEW
        val uri = if (ask) intent.data else IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        lifecycleScope.launch {
            val bytes = uri?.let { withContext(Dispatchers.IO) { read(it) } }
            if (bytes == null) {
                Toast.makeText(this@ForkImportActivity, R.string.incoming_unsupported, Toast.LENGTH_LONG).show()
            } else {
                bus.submit(IncomingFile(bytes, ask))
                startActivity(
                    Intent(this@ForkImportActivity, MainActivity::class.java).addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP,
                    ),
                )
            }
            finish()
        }
    }

    /** The file's content; null if it cannot be read, is too large or is another kind of file. */
    private fun read(uri: Uri): ByteArray? = runCatching {
        // Only files other apps hand over, never a path into this app's own storage.
        require(uri.scheme == "content")
        var name: String? = null
        contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) name = it.getString(0)
        }
        val fileName = (name ?: uri.lastPathSegment).orEmpty().lowercase()
        val type = intent.type.orEmpty()
        val known = EXTENSIONS.any { fileName.endsWith(it) } ||
            // Some apps hand over a file without a telling name.
            ('.' !in fileName && type != "text/plain" && type != "application/octet-stream")
        require(known)
        contentResolver.openInputStream(uri)?.use { input ->
            val out = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                require(out.size() <= MAX_BYTES)
            }
            out.toByteArray()
        }
    }.getOrNull()

    private companion object {
        val EXTENSIONS = listOf(".json", ".md", ".markdown", ".zip")
        const val MAX_BYTES = 200 * 1024 * 1024
    }
}
