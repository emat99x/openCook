/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.food.opencook.BuildConfig
import com.food.opencook.R
import com.food.opencook.data.update.WhatsNew

/** Once after an update: what changed. */
@Composable
fun ForkWhatsNewDialog() {
    val context = LocalContext.current
    var show by remember { mutableStateOf(WhatsNew.due(context, BuildConfig.VERSION_NAME)) }
    if (!show) return
    val close = {
        WhatsNew.seen(context, BuildConfig.VERSION_NAME)
        show = false
    }
    AlertDialog(
        onDismissRequest = close,
        title = { Text(stringResource(R.string.whats_new_title, stringResource(R.string.whats_new_since))) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                // One block per pre-release: a line without bullet is its heading.
                stringResource(R.string.whats_new_text).lines().filter { it.isNotBlank() }.forEach { line ->
                    if (line.startsWith("•")) Text(line)
                    else Text(line, style = MaterialTheme.typography.titleSmall)
                }
            }
        },
        confirmButton = { Button(onClick = close) { Text(stringResource(R.string.backup_ok)) } },
    )
}

/** More → General: the switch for that dialog. */
@Composable
fun ForkWhatsNewRow() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(WhatsNew.enabled(context)) }
    val set = { value: Boolean ->
        WhatsNew.setEnabled(context, value)
        enabled = value
    }
    SettingsRow(
        icon = Icons.Outlined.NewReleases,
        title = stringResource(R.string.whats_new_setting),
        subtitle = stringResource(R.string.whats_new_setting_hint),
        onClick = { set(!enabled) },
        trailing = { Switch(checked = enabled, onCheckedChange = set) },
    )
}
