/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.food.opencook.R
import com.food.opencook.widget.ForkShoppingWidget
import kotlinx.coroutines.launch
import com.food.opencook.ui.theme.Accent
import com.food.opencook.ui.theme.AccentStore

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForkAccentRow(enabled: Boolean) {
    val context = LocalContext.current
    val accent = AccentStore.accent(context)
    var picking by remember { mutableStateOf(false) }

    SettingsRow(
        icon = Icons.Outlined.ColorLens,
        title = stringResource(R.string.accent_title),
        subtitle = stringResource(accent.label),
        onClick = { picking = true },
        showChevron = true,
        enabled = enabled,
    )
    val scope = rememberCoroutineScope()
    if (!picking || !enabled) return
    AlertDialog(
        onDismissRequest = { picking = false },
        title = { Text(stringResource(R.string.accent_title)) },
        text = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Accent.entries.forEach { choice ->
                    val name = stringResource(choice.label)
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(choice.light)
                            .selectable(selected = choice == accent, onClick = {
                                AccentStore.set(context, choice)
                                scope.launch { ForkShoppingWidget.refresh(context.applicationContext) }
                                picking = false
                            })
                            .semantics { contentDescription = name },
                        contentAlignment = Alignment.Center,
                    ) {
                        if (choice == accent) Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = { picking = false }) { Text(stringResource(R.string.processing_cancel)) }
        },
    )
}
