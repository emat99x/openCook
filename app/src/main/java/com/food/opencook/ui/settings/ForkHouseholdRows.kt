/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.food.opencook.R
import com.food.opencook.ui.components.ForkDangerFill
import com.food.opencook.ui.components.ForkStepButton
import com.food.opencook.ui.components.forkDangerText
import com.food.opencook.ui.theme.Spacing
import kotlinx.coroutines.launch

/** Name and invite code of the household (tap the code to copy it). */
@Composable
fun ForkHouseholdRows(name: String, code: String) {
    SettingsRow(
        icon = Icons.Outlined.Home,
        title = name.ifBlank { "—" },
        subtitle = stringResource(R.string.settings_household_hint),
    )
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val copied = stringResource(R.string.settings_household_code_copied)
    SettingsRow(
        icon = Icons.Outlined.Key,
        title = stringResource(R.string.settings_household_code_label),
        subtitle = code,
        onClick = {
            scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("openCook", code))) }
            Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
        },
    )
}

@Composable
fun ForkHouseholdSizeRow(size: Int, onChange: (Int) -> Unit) {
    SettingsRow(
        icon = Icons.Outlined.Group,
        title = stringResource(R.string.settings_household_size_label),
        subtitle = stringResource(R.string.settings_household_size_hint),
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ForkStepButton("−", onClick = { onChange(size - 1) }, enabled = size > 1)
                Text("$size", style = MaterialTheme.typography.titleMedium)
                ForkStepButton("+", onClick = { onChange(size + 1) })
            }
        },
    )
}

/** "Leave household" with its confirmation. */
@Composable
fun ForkLeaveHouseholdRow(onLeave: () -> Unit) {
    var confirm by remember { mutableStateOf(false) }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.settings_leave_confirm_title)) },
            text = { Text(stringResource(R.string.settings_leave_confirm_text_fork)) },
            confirmButton = {
                Button(
                    onClick = {
                        confirm = false
                        onLeave()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForkDangerFill, contentColor = Color.White),
                ) { Text(stringResource(R.string.settings_household_leave)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.processing_cancel)) }
            },
        )
    }
    SettingsRow(
        icon = Icons.AutoMirrored.Outlined.Logout,
        title = stringResource(R.string.settings_household_leave),
        subtitle = stringResource(R.string.settings_household_leave_hint_fork),
        tint = forkDangerText(),
        onClick = { confirm = true },
    )
}
