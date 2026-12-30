/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * Downloads [url] into [target]. A broken or silent connection is opened again and continues
 * where it stopped (HTTP Range); it gives up only after [maxFailures] tries without progress.
 */
object ResumableDownload {
    fun run(
        url: String,
        target: File,
        size: Long,
        maxFailures: Int = 20,
        readTimeoutMillis: Int = 20_000,
        pause: (Int) -> Unit = { Thread.sleep(minOf(it, 10) * 1000L) },
        isCancelled: () -> Boolean = { false },
        onProgress: (Long) -> Unit = {},
    ) {
        if (target.length() > size) target.delete()
        var failures = 0
        while (target.length() < size) {
            if (isCancelled()) throw IOException("Cancelled")
            val before = target.length()
            try {
                transfer(url, target, size, readTimeoutMillis, isCancelled, onProgress)
            } catch (e: IOException) {
                if (isCancelled()) throw e
            }
            if (target.length() >= size) break
            failures = if (target.length() > before) 1 else failures + 1
            if (failures >= maxFailures) throw IOException("No progress")
            pause(failures)
        }
    }

    private fun transfer(
        url: String,
        target: File,
        size: Long,
        readTimeoutMillis: Int,
        isCancelled: () -> Boolean,
        onProgress: (Long) -> Unit,
    ) {
        val have = target.length()
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 15_000
        connection.readTimeout = readTimeoutMillis
        connection.setRequestProperty("User-Agent", "openCook-ematlabs")
        if (have > 0) connection.setRequestProperty("Range", "bytes=$have-")
        try {
            val append = when (connection.responseCode) {
                HttpURLConnection.HTTP_PARTIAL -> true
                HttpURLConnection.HTTP_OK -> false
                else -> throw IOException("HTTP ${connection.responseCode}")
            }
            var done = if (append) have else 0L
            connection.inputStream.use { input ->
                FileOutputStream(target, append).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (done < size && !isCancelled()) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        done += count
                        onProgress(done)
                    }
                }
            }
        } finally {
            connection.disconnect()
        }
    }
}
