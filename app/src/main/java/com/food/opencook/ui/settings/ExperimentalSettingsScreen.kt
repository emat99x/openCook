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

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.R

/** Features still being tried out; all of them are off by default. */
@Composable
fun ExperimentalSettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val collectionFolders by viewModel.collectionFolders.collectAsStateWithLifecycle()

    SettingsSubScreen(stringResource(R.string.settings_experimental), onBack) {
        SettingsRow(
            icon = Icons.Outlined.Folder,
            title = stringResource(R.string.settings_collection_folders),
            subtitle = stringResource(R.string.settings_collection_folders_hint),
            trailing = {
                Switch(checked = collectionFolders, onCheckedChange = { viewModel.setCollectionFolders(it) })
            },
        )
    }
}
