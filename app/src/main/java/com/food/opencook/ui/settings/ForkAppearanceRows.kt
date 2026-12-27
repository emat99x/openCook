/*
 *  openCook
 *  Copyright (C) 2026 olie.xdev <olie.xdeveloper@googlemail.com>
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.food.opencook.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.R
import com.food.opencook.ui.theme.Spacing
import com.food.opencook.ui.theme.ThemeMode
import com.food.opencook.ui.theme.ThemeModeStore

/** The rows this fork adds to the appearance screen: theme, collection folders, recipe language. */
@Composable
internal fun ForkAppearanceRows(viewModel: SettingsViewModel) {
    val context = LocalContext.current
    val themeMode = ThemeModeStore.mode(context)
    val collectionFolders by viewModel.collectionFolders.collectAsStateWithLifecycle()
    val contentLanguage by viewModel.contentLanguage.collectAsStateWithLifecycle()
    var pickingTheme by remember { mutableStateOf(false) }
    var pickingLanguage by remember { mutableStateOf(false) }

    SettingsRow(
        icon = Icons.Outlined.DarkMode,
        title = stringResource(R.string.settings_theme),
        subtitle = stringResource(themeMode.label),
        onClick = { pickingTheme = true },
        showChevron = true,
    )
    SettingsRow(
        icon = Icons.Outlined.Folder,
        title = stringResource(R.string.settings_collection_folders),
        subtitle = stringResource(R.string.settings_collection_folders_hint),
        trailing = {
            Switch(checked = collectionFolders, onCheckedChange = { viewModel.setCollectionFolders(it) })
        },
    )
    SettingsRow(
        icon = Icons.Outlined.Language,
        title = stringResource(R.string.settings_content_language),
        subtitle = contentLanguageLabel(contentLanguage),
        onClick = { pickingLanguage = true },
        showChevron = true,
    )

    if (pickingTheme) {
        AlertDialog(
            onDismissRequest = { pickingTheme = false },
            title = { Text(stringResource(R.string.settings_theme)) },
            text = {
                Column {
                    ThemeMode.entries.forEach { mode ->
                        val pick = {
                            pickingTheme = false
                            ThemeModeStore.set(context, mode)
                        }
                        Row(
                            Modifier.fillMaxWidth().clickable(onClick = pick).padding(vertical = Spacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                        ) {
                            RadioButton(selected = themeMode == mode, onClick = pick)
                            Text(stringResource(mode.label))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(onClick = { pickingTheme = false }) {
                    Text(stringResource(R.string.processing_cancel))
                }
            },
        )
    }
    if (pickingLanguage) {
        ContentLanguageDialog(
            current = contentLanguage,
            onPick = { viewModel.setContentLanguage(it); pickingLanguage = false },
            onDismiss = { pickingLanguage = false },
        )
    }
}
