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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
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
import androidx.compose.ui.text.style.TextOverflow
import com.food.opencook.R

/**
 * Replaces the top bar while collection folders are marked. [name] is the only marked folder,
 * or null when there are several: renaming and choosing a symbol need exactly one.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FolderTopBar(
    name: String?,
    count: Int,
    onClose: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    shareAction: @Composable () -> Unit,
) {
    TopAppBar(
        title = {
            Text(
                name ?: stringResource(R.string.folders_marked, count),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        navigationIcon = {
            IconButton(onClick = onClose) {
                Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.recipes_folder_unmark))
            }
        },
        actions = {
            if (name != null) {
                IconButton(onClick = onRename) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.recipes_folder_rename))
                }
            }
            shareAction()
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.folder_delete))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    )
}

/** Deleting folders takes their recipes with them, so it is asked for once more. */
@Composable
internal fun DeleteFoldersDialog(folders: Int, recipes: Int, onDelete: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.folder_delete_title)) },
        text = { Text(stringResource(R.string.folder_delete_text, folders, recipes)) },
        confirmButton = {
            TextButton(onClick = onDelete) {
                Text(stringResource(R.string.folder_delete_confirm), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.processing_cancel)) }
        },
    )
}

/** Grid of symbols for one folder; a tap picks and closes. */
@Composable
internal fun FolderIconDialog(selected: String?, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    // The plain folder first: it is what a folder without a choice shows.
    val choices: List<FolderSymbol?> = listOf<FolderSymbol?>(null) + FOLDER_SYMBOLS
    val current = selected?.takeIf { key -> FOLDER_SYMBOLS.any { it.key == key } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.folder_icon)) },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(56.dp),
                modifier = Modifier.heightIn(max = 360.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(choices) { symbol ->
                    val picked = symbol?.key == current
                    Box(
                        Modifier
                            .aspectRatio(1f)
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (picked) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHighest,
                            )
                            .selectable(selected = picked, onClick = { onPick(symbol?.key) }),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            symbol?.icon ?: Icons.Outlined.Folder,
                            contentDescription = stringResource(symbol?.label ?: R.string.folder_icon_default),
                            tint = if (picked) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.processing_cancel)) }
        },
    )
}

/** Asks for the new name; a name that is already taken needs a second tap to merge. */
@Composable
internal fun RenameFolderDialog(
    name: String,
    renamable: Boolean,
    folderKeys: Set<String>,
    iconKey: String?,
    onIcon: () -> Unit,
    onRename: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var value by rememberSaveable { mutableStateOf(name) }
    val target = RecipeFolders.mergeTarget(folderKeys, name, value)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (renamable) stringResource(R.string.recipes_folder_rename)
                else stringResource(R.string.recipes_folder_none),
            )
        },
        text = {
            Column {
            if (renamable) OutlinedTextField(
                value = value,
                onValueChange = { value = it.replace("\n", " ") },
                singleLine = true,
                supportingText = target?.let {
                    { Text(stringResource(R.string.recipes_folder_merge_hint, it)) }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            TextButton(onClick = onIcon, modifier = Modifier.padding(top = 8.dp)) {
                Icon(folderIcon(iconKey), contentDescription = null, modifier = Modifier.size(24.dp))
                Text(stringResource(R.string.folder_icon), modifier = Modifier.padding(start = 8.dp))
            }
            }
        },
        confirmButton = {
            if (renamable) TextButton(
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
