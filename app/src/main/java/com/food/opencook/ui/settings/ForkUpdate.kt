/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.compose.material3.Button
import android.text.format.DateUtils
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
import com.food.opencook.data.update.DownloadState
import com.food.opencook.data.update.Release
import com.food.opencook.data.update.ReleaseFeed
import com.food.opencook.data.update.UpdateChannelStore
import com.food.opencook.data.update.UpdateDownloadService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject

private const val RELEASES_URL = "https://api.github.com/repos/ematlabs/openCook/releases?per_page=100"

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
        // The download runs in a service and reports here, also after the screen was left.
        viewModelScope.launch {
            UpdateDownloadService.downloadState.collect { download ->
                when (download) {
                    DownloadState.Idle -> Unit
                    is DownloadState.Running -> _state.value = UpdateState.Downloading(download.fraction)
                    is DownloadState.Done -> _state.value = UpdateState.Ready(download.apk)
                    DownloadState.Failed -> _state.value = UpdateState.Failed
                }
            }
        }
    }

    fun check() {
        // A running download keeps its dialog; a finished or failed one is forgotten.
        if (UpdateDownloadService.downloadState.value is DownloadState.Running) return
        UpdateDownloadService.cancel(context)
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
        UpdateDownloadService.start(context, release)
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
        UpdateDownloadService.cancel(context)
        _state.value = UpdateState.Idle
    }

    private fun open(url: String): HttpURLConnection = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "openCook-ematlabs")
        check(responseCode == 200) { "HTTP $responseCode" }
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
                            megabytes(current.release.size),
                        )
                        is UpdateState.ConfirmMobile -> stringResource(
                            R.string.update_mobile_warning,
                            megabytes(current.release.size),
                        )
                        is UpdateState.Downloading -> stringResource(R.string.update_downloading)
                        is UpdateState.Ready -> stringResource(R.string.update_ready)
                        UpdateState.Failed -> stringResource(R.string.update_failed)
                        UpdateState.Idle -> ""
                    },
                )
                if (current is UpdateState.Downloading) {
                    LinearProgressIndicator(progress = { current.fraction }, modifier = Modifier.fillMaxWidth())
                    Text("${(current.fraction * 100).toInt()} %")
                }
            }
        },
        confirmButton = {
            when (current) {
                is UpdateState.Available -> Button(onClick = { viewModel.download(current.release) }) {
                    Text(stringResource(R.string.update_download))
                }
                is UpdateState.ConfirmMobile -> Button(
                    onClick = { viewModel.download(current.release, onMobileConfirmed = true) },
                ) {
                    Text(stringResource(R.string.update_mobile_confirm))
                }
                // The dialog stays, so the install can be started again after allowing it.
                is UpdateState.Ready -> Button(onClick = { install(context, current.apk) }) {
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

/** The real size of the APK in MB, rounded. */
internal fun megabytes(bytes: Long): Int = Math.round(bytes / 1_000_000.0).toInt()
