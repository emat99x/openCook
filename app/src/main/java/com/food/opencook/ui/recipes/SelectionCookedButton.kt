/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.recipes

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.food.opencook.R

/** Cooked / not cooked for the selected recipes. */
@Composable
internal fun SelectionCookedButton(count: Int, onSet: (Boolean) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(Icons.Outlined.Restaurant, contentDescription = stringResource(R.string.recipe_cooked_mark))
    }
    DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.recipe_cooked_mark)) },
            onClick = { open = false; onSet(true) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.selection_not_cooked)) },
            onClick = { open = false; confirm = true },
        )
    }
    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.selection_not_cooked)) },
            text = { Text(stringResource(R.string.selection_not_cooked_text, count)) },
            confirmButton = {
                TextButton(onClick = { confirm = false; onSet(false) }) { Text(stringResource(R.string.backup_ok)) }
            },
            dismissButton = {
                TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.processing_cancel)) }
            },
        )
    }
}
