/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

import android.app.DownloadManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import com.food.opencook.MainActivity
import com.food.opencook.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** Where the download of an update stands. Outlives screens; reset by [UpdateDownloadService.cancel]. */
sealed interface DownloadState {
    data object Idle : DownloadState
    data class Running(val fraction: Float) : DownloadState
    data class Done(val apk: File) : DownloadState
    data object Failed : DownloadState
}

/**
 * Loads the update as a foreground service, so Android keeps the app and its connection alive
 * while another app is open or the screen is locked. A partial file is kept after a failure and
 * continued next time.
 */
class UpdateDownloadService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val url = intent?.getStringExtra(URL_EXTRA)
        val size = intent?.getLongExtra(SIZE_EXTRA, 0L) ?: 0L
        // Android insists on this soon after startForegroundService, whatever happens next.
        val notification = notification(0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        if (url == null || size <= 0) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val run = generation.incrementAndGet()
        thread(name = "update-download") { download(url, size, run, startId) }
        return START_NOT_STICKY
    }

    private fun download(url: String, size: Long, run: Int, startId: Int) {
        val cancelled = { run != generation.get() }
        val wake = getSystemService(PowerManager::class.java)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "openCook:update")
        @Suppress("DEPRECATION")
        val wifi = applicationContext.getSystemService(WifiManager::class.java)
            .createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "openCook:update")
        var shown = 0
        val result = runCatching {
            wake.acquire(30 * 60 * 1000L)
            wifi.acquire()
            val apk = file(this)
            val prefs = getSharedPreferences(PREFS, MODE_PRIVATE)
            // A partial file is only worth continuing if it belongs to this release.
            if (prefs.getString("url", null) != url) {
                apk.delete()
                prefs.edit().putString("url", url).apply()
            }
            ResumableDownload.run(url, apk, size, isCancelled = cancelled) { done ->
                if (cancelled()) return@run
                state.value = DownloadState.Running((done.toFloat() / size).coerceIn(0f, 1f))
                val percent = (done * 100 / size).toInt()
                if (percent != shown) {
                    shown = percent
                    manager().notify(NOTIFICATION_ID, notification(percent))
                }
            }
            // Only a complete build of this very app may be handed to the installer.
            val info = packageManager.getPackageArchiveInfo(apk.path, 0)
            if (apk.length() != size || info?.packageName != packageName) {
                apk.delete()
                error("Not a usable APK")
            }
            apk
        }
        runCatching { wifi.release() }
        runCatching { wake.release() }
        if (cancelled()) return
        state.value = result.fold({ DownloadState.Done(it) }, { DownloadState.Failed })
        stopForeground(STOP_FOREGROUND_REMOVE)
        if (result.isSuccess) manager().notify(DONE_ID, notification(null))
        stopSelf(startId)
    }

    private fun manager() = getSystemService(NotificationManager::class.java)

    /** Progress in percent, or null for "ready to install". */
    private fun notification(percent: Int?): Notification {
        manager().createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.update_title), NotificationManager.IMPORTANCE_LOW),
        )
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(getString(if (percent == null) R.string.update_ready else R.string.update_downloading))
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setAutoCancel(percent == null)
            .apply { if (percent != null) setProgress(100, percent, false).setOngoing(true) }
            .build()
    }

    companion object {
        private const val CHANNEL = "fork_update"
        private const val NOTIFICATION_ID = 7301
        private const val DONE_ID = 7302
        private const val PREFS = "fork_update_download"
        private const val URL_EXTRA = "url"
        private const val SIZE_EXTRA = "size"

        private val generation = AtomicInteger()
        private val state = MutableStateFlow<DownloadState>(DownloadState.Idle)
        val downloadState = state.asStateFlow()

        private fun file(context: Context) =
            File(File(context.cacheDir, "updates").apply { mkdirs() }, "update.apk")

        fun start(context: Context, release: Release) {
            removeSystemDownload(context)
            state.value = DownloadState.Running(0f)
            context.startForegroundService(
                Intent(context, UpdateDownloadService::class.java)
                    .putExtra(URL_EXTRA, release.apkUrl)
                    .putExtra(SIZE_EXTRA, release.size),
            )
        }

        /** Stops a running download, drops its file and forgets the result. */
        fun cancel(context: Context) {
            if (state.value is DownloadState.Running) {
                generation.incrementAndGet()
                context.stopService(Intent(context, UpdateDownloadService::class.java))
                file(context).delete()
            }
            state.value = DownloadState.Idle
        }

        /** A download an older version left with Android's download service. */
        private fun removeSystemDownload(context: Context) {
            val old = context.getSharedPreferences("fork_update", Context.MODE_PRIVATE)
            val id = old.getLong("id", -1L)
            if (id < 0) return
            runCatching { context.getSystemService(DownloadManager::class.java).remove(id) }
            // Only these two keys: the same file holds the pre-release switch.
            old.edit().remove("id").remove("url").apply()
        }
    }
}
