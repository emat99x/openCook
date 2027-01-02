/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.util

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** The app's own log for More → Debug: the last crash, kept in a file, and this app's logcat. */
object ForkCrashLog {
    private const val LOG_LINES = 600

    private fun file(context: Context) = File(context.filesDir, "debug/crash.txt")

    /** Notes an uncaught error before Android ends the app; the usual handling still follows. */
    fun install(context: Context, version: String) {
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching {
                file(app).apply { parentFile?.mkdirs() }.writeText(report(version, thread.name, error, Date()))
            }
            previous?.uncaughtException(thread, error)
        }
    }

    fun report(version: String, thread: String, error: Throwable, at: Date): String =
        "${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(at)}\n" +
            "openCook $version, Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}), " +
            "${Build.MANUFACTURER} ${Build.MODEL}\n" +
            "Thread: $thread\n\n${error.stackTraceToString()}"

    fun lastCrash(context: Context): String? =
        runCatching { file(context).takeIf { it.exists() }?.readText() }.getOrNull()

    /** The newest lines this app wrote to logcat (Android only hands an app its own). Blocks. */
    fun logcat(): String = runCatching {
        val process = ProcessBuilder("logcat", "-d", "-v", "time", "-t", LOG_LINES.toString())
            .redirectErrorStream(true).start()
        process.inputStream.bufferedReader().use { it.readText() }.also { process.waitFor() }
    }.getOrElse { it.toString() }
}
