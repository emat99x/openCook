/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import android.text.format.DateUtils
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.food.opencook.BuildConfig
import com.food.opencook.R
import com.food.opencook.data.update.Release
import com.food.opencook.data.update.ReleaseFeed
import com.food.opencook.data.update.UpdateChannelStore
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

private const val RELEASES_URL = "https://api.github.com/repos/emat99x/openCook/releases?per_page=100"

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: Release) : UpdateState
    /** Not on Wi-Fi: the download waits for a second, explicit yes. */
    data class ConfirmMobile(val release: Release) : UpdateState
    data class Downloading(val fraction: Float) : UpdateState
    data class Ready(val apk: File) : UpdateState
    data object Failed : UpdateState
}

/** Checks GitHub for a newer build and downloads it. Only ever runs on a tap. */
@HiltViewModel
class ForkUpdateViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state = _state.asStateFlow()
    private var job: Job? = null

    private val checks get() = context.getSharedPreferences("fork_update_check", Context.MODE_PRIVATE)
    private val _lastCheck = MutableStateFlow(0L)
    /** When GitHub was last asked successfully; 0 = never. */
    val lastCheck = _lastCheck.asStateFlow()

    init {
        _lastCheck.value = checks.getLong("at", 0L)
    }

    fun check() {
        job?.cancel()
        _state.value = UpdateState.Checking
        job = viewModelScope.launch {
            val result = runCatching {
                withContext(Dispatchers.IO) {
                    val json = open(RELEASES_URL).inputStream.use { it.readBytes().decodeToString() }
                    ReleaseFeed.newer(json, BuildConfig.VERSION_NAME, UpdateChannelStore.preReleases(context))
                }
            }
            ensureActive()
            if (result.isSuccess) {
                val now = System.currentTimeMillis()
                checks.edit().putLong("at", now).apply()
                _lastCheck.value = now
            }
            _state.value = result.fold(
                { if (it == null) UpdateState.UpToDate else UpdateState.Available(it) },
                { UpdateState.Failed },
            )
        }
    }

    fun download(release: Release, onMobileConfirmed: Boolean = false) {
        if (!onMobileConfirmed && !onWifi()) {
            _state.value = UpdateState.ConfirmMobile(release)
            return
        }
        job?.cancel()
        _state.value = UpdateState.Downloading(0f)
        job = viewModelScope.launch {
            val result = runCatching { withContext(Dispatchers.IO) { fetch(release) } }
            ensureActive()
            _state.value = result.fold({ UpdateState.Ready(it) }, { UpdateState.Failed })
        }
    }

    /** Wi-Fi or cable. A VPN reports what it runs over, so it counts as that. */
    private fun onWifi(): Boolean {
        val manager = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
        return network.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            network.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    fun dismiss() {
        job?.cancel()
        if (_state.value is UpdateState.Downloading) cancelDownload()
        _state.value = UpdateState.Idle
    }

    private fun open(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "openCook-emat99x")
        check(responseCode == 200) { "HTTP $responseCode" }
    }

    private val downloads get() = context.getSystemService(DownloadManager::class.java)
    private val prefs get() = context.getSharedPreferences("fork_update", Context.MODE_PRIVATE)

    /**
     * Android's download service does the transfer, so it carries on while the app is in the
     * background or the screen is locked. The same release is picked up again, not restarted.
     */
    private suspend fun fetch(release: Release): File {
        val apk = File(context.getExternalFilesDir("updates"), "update.apk")
        var id = prefs.getLong("id", -1L)
        if (prefs.getString("url", null) != release.apkUrl || status(id) == null) {
            cancelDownload()
            apk.delete()
            id = downloads.enqueue(
                DownloadManager.Request(Uri.parse(release.apkUrl))
                    .setTitle("openCook ${release.versionName}")
                    .addRequestHeader("User-Agent", "openCook-emat99x")
                    .setAllowedOverMetered(true)
                    .setDestinationInExternalFilesDir(context, "updates", "update.apk"),
            )
            prefs.edit().putLong("id", id).putString("url", release.apkUrl).apply()
        }
        while (true) {
            val (status, done) = status(id) ?: error("Download gone")
            if (status == DownloadManager.STATUS_SUCCESSFUL) break
            if (status == DownloadManager.STATUS_FAILED) {
                cancelDownload()
                error("Download failed")
            }
            _state.value = UpdateState.Downloading((done.toFloat() / release.size).coerceIn(0f, 1f))
            delay(500)
        }
        // Only a complete build of this very app may be handed to the installer.
        val info = context.packageManager.getPackageArchiveInfo(apk.path, 0)
        if (apk.length() != release.size || info?.packageName != context.packageName) {
            cancelDownload()
            error("Not a usable APK")
        }
        return apk
    }

    /** Status and bytes so far; null if the system no longer knows the download. */
    private fun status(id: Long): Pair<Int, Long>? =
        downloads.query(DownloadManager.Query().setFilterById(id))?.use { c ->
            if (!c.moveToFirst()) return@use null
            c.getInt(c.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)) to
                c.getLong(c.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
        }

    private fun cancelDownload() {
        val id = prefs.getLong("id", -1L)
        if (id >= 0) downloads.remove(id)
        prefs.edit().clear().apply()
    }
}

/** More → Check for update. */
@Composable
fun ForkUpdateRow() {
    val viewModel: ForkUpdateViewModel = hiltViewModel(
        viewModelStoreOwner = LocalActivity.current as ComponentActivity,
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lastCheck by viewModel.lastCheck.collectAsStateWithLifecycle()

    SettingsRow(
        icon = Icons.Outlined.SystemUpdate,
        title = stringResource(R.string.update_check),
        subtitle = if (lastCheck == 0L) {
            stringResource(R.string.update_never_checked)
        } else {
            stringResource(
                R.string.update_last_checked,
                DateUtils.formatDateTime(
                    context, lastCheck,
                    DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
                ),
            )
        },
        onClick = viewModel::check,
    )

    val current = state
    if (current is UpdateState.Idle) return
    AlertDialog(
        onDismissRequest = { if (current !is UpdateState.Downloading) viewModel.dismiss() },
        title = { Text(stringResource(R.string.update_title)) },
        text = {
            Column {
                Text(
                    when (current) {
                        UpdateState.Checking -> stringResource(R.string.update_checking)
                        UpdateState.UpToDate -> stringResource(R.string.update_none)
                        is UpdateState.Available -> stringResource(
                            R.string.update_available,
                            current.release.versionName,
                            (current.release.size / 1_000_000).toInt(),
                        )
                        is UpdateState.ConfirmMobile -> stringResource(
                            R.string.update_mobile_warning,
                            (current.release.size / 1_000_000).toInt(),
                        )
                        is UpdateState.Downloading -> stringResource(R.string.update_downloading)
                        is UpdateState.Ready -> stringResource(R.string.update_ready)
                        UpdateState.Failed -> stringResource(R.string.update_failed)
                        UpdateState.Idle -> ""
                    },
                )
                if (current is UpdateState.Downloading) {
                    LinearProgressIndicator(progress = { current.fraction }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            when (current) {
                is UpdateState.Available -> TextButton(onClick = { viewModel.download(current.release) }) {
                    Text(stringResource(R.string.update_download))
                }
                is UpdateState.ConfirmMobile -> TextButton(
                    onClick = { viewModel.download(current.release, onMobileConfirmed = true) },
                ) {
                    Text(stringResource(R.string.update_mobile_confirm))
                }
                // The dialog stays, so the install can be started again after allowing it.
                is UpdateState.Ready -> TextButton(onClick = { install(context, current.apk) }) {
                    Text(stringResource(R.string.update_install))
                }
                else -> Unit
            }
        },
        dismissButton = {
            val done = current is UpdateState.UpToDate || current is UpdateState.Failed
            TextButton(onClick = viewModel::dismiss) {
                Text(stringResource(if (done) R.string.backup_ok else R.string.processing_cancel))
            }
        },
    )
}

/** Hands the APK to Android, which asks for confirmation; first for the permission if needed. */
private fun install(context: Context, apk: File) {
    if (!context.packageManager.canRequestPackageInstalls()) {
        context.startActivity(
            Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}")),
        )
        return
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.forkfiles", apk)
    context.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
    )
}
