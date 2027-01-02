/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.recipeimport

import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.R
import com.food.opencook.data.recipeimport.ChoiceRequest

/** Imports files handed to the app and shows the choice of recipes for any file import. */
@Composable
fun ForkIncomingImport(viewModel: ImportViewModel, snackbar: SnackbarHostState) {
    val incoming by viewModel.incoming.collectAsStateWithLifecycle()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val request by viewModel.choice.collectAsStateWithLifecycle()
    val resources = LocalResources.current

    LaunchedEffect(incoming, state) {
        if (state !is ImportState.Running) viewModel.importIncoming()
    }
    LaunchedEffect(state) {
        val message = when (val s = state) {
            is ImportState.Done -> resources.getString(R.string.import_done, s.imported, s.skipped)
            is ImportState.Error -> resources.getString(R.string.import_error, s.message)
            else -> return@LaunchedEffect
        }
        snackbar.showSnackbar(message)
        viewModel.reset()
    }
    request?.let { ChoiceDialog(it) }
}

@Composable
private fun ChoiceDialog(request: ChoiceRequest) {
    var picked by remember(request) { mutableStateOf(request.names.indices.toSet()) }
    val single = request.names.size == 1
    val unnamed = stringResource(R.string.import_share_fallback_name)
    AlertDialog(
        onDismissRequest = { request.answer.complete(null) },
        title = { Text(stringResource(R.string.incoming_title)) },
        text = {
            Column {
            request.newerVersion?.let { NewerVersionWarning(it) }
            if (single) {
                Text(stringResource(R.string.incoming_single, request.names[0] ?: unnamed))
            } else {
                Column {
                    CheckRow(stringResource(R.string.incoming_all), picked.size == request.names.size) { on ->
                        picked = if (on) request.names.indices.toSet() else emptySet()
                    }
                    HorizontalDivider()
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(request.names.size) { index ->
                            CheckRow(request.names[index] ?: unnamed, index in picked) { on ->
                                picked = if (on) picked + index else picked - index
                            }
                        }
                    }
                }
            }
            }
        },
        confirmButton = {
            Button(onClick = { request.answer.complete(picked) }, enabled = picked.isNotEmpty()) {
                Text(
                    if (single) stringResource(R.string.incoming_import)
                    else stringResource(R.string.incoming_import_count, picked.size),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = { request.answer.complete(null) }) {
                Text(stringResource(R.string.processing_cancel))
            }
        },
    )
}

@Composable
internal fun NewerVersionWarning(version: String) {
    Text(
        stringResource(R.string.import_newer_version, version),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, onValueChange = onChange).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(label, modifier = Modifier.padding(start = 12.dp))
    }
}
