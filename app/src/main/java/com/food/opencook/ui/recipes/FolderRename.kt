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

package com.food.opencook.ui.recipes

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import com.food.opencook.R

/** Replaces the top bar while a collection folder is marked. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FolderTopBar(name: String, onClose: () -> Unit, onRename: () -> Unit) {
    TopAppBar(
        title = { Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.recipes_folder_unmark))
            }
        },
        actions = {
            IconButton(onClick = onRename) {
                Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.recipes_folder_rename))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

/** Asks for the new name; a name that is already taken needs a second tap to merge. */
@Composable
internal fun RenameFolderDialog(
    name: String,
    folderKeys: Set<String>,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by rememberSaveable { mutableStateOf(name) }
    val target = RecipeFolders.mergeTarget(folderKeys, name, value)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.recipes_folder_rename)) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it.replace("\n", " ") },
                singleLine = true,
                supportingText = target?.let {
                    { Text(stringResource(R.string.recipes_folder_merge_hint, it)) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = { onRename(target ?: value.trim()) },
                enabled = value.isNotBlank() && value.trim() != name,
            ) {
                Text(stringResource(if (target != null) R.string.recipes_folder_merge else R.string.recipes_folder_rename_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.processing_cancel)) }
        },
    )
}
