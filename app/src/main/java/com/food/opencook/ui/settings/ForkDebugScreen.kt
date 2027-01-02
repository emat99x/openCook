/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import android.content.ClipData
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import com.food.opencook.BuildConfig
import com.food.opencook.R
import com.food.opencook.ui.LocalSnackbarHostState
import com.food.opencook.ui.theme.Spacing
import com.food.opencook.util.ForkCrashLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val DEBUG_ROUTE = "settings_debug"

/** More → Debug: the log, to find out why the app crashed. */
@Composable
fun ForkDebugScreen(onBack: () -> Unit) {
    var showLog by rememberSaveable { mutableStateOf(false) }
    if (showLog) {
        BackHandler { showLog = false }
        LogView(onBack = { showLog = false })
    } else {
        SettingsSubScreen(stringResource(R.string.debug_title), onBack) {
            SettingsRow(
                icon = Icons.Outlined.Description,
                title = stringResource(R.string.debug_view_log),
                subtitle = stringResource(R.string.debug_subtitle),
                onClick = { showLog = true },
                showChevron = true,
            )
        }
    }
}

@Composable
private fun LogView(onBack: () -> Unit) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val snackbar = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()
    val noCrash = stringResource(R.string.debug_no_crash)
    val crashTitle = stringResource(R.string.debug_last_crash)
    val logTitle = stringResource(R.string.debug_log)
    val copied = stringResource(R.string.debug_copied)
    val text by produceState<String?>(null) {
        value = withContext(Dispatchers.IO) {
            val crash = ForkCrashLog.lastCrash(context) ?: noCrash
            "== $crashTitle ==\n$crash\n\n== $logTitle (${BuildConfig.VERSION_NAME}) ==\n${ForkCrashLog.logcat()}"
        }
    }
    SettingsSubScreen(stringResource(R.string.debug_view_log), onBack) {
        val log = text ?: return@SettingsSubScreen
        SettingsIntro(stringResource(R.string.debug_privacy))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = Spacing.screen),
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Button(onClick = {
                scope.launch {
                    clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("openCook log", log.take(MAX_SENT))))
                    snackbar.showSnackbar(copied)
                }
            }) { Text(stringResource(R.string.debug_copy)) }
            OutlinedButton(onClick = {
                val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, log.take(MAX_SENT))
                runCatching { context.startActivity(Intent.createChooser(send, null)) }
            }) { Text(stringResource(R.string.debug_share)) }
        }
        SelectionContainer {
            Text(
                log,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.padding(Spacing.screen),
            )
        }
    }
}

/** Android cannot hand a much longer text to another app in one piece; the crash stands first. */
private const val MAX_SENT = 200_000
