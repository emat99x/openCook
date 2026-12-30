/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.ui.recipeimport

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.R
import kotlinx.coroutines.CompletableDeferred

/** [collection] null means "no collection". */
data class CollectionChoice(val collection: String?)

class CollectionRequest(val recipeName: String, val options: List<String>, val suggested: String?) {
    val answer = CompletableDeferred<CollectionChoice?>()
}

@Composable
fun ForkCollectionDialog(viewModel: ImportViewModel) {
    val pending by viewModel.collectionRequest.collectAsStateWithLifecycle()
    val request = pending ?: return
    var selected by remember(request) { mutableStateOf(request.suggested) }

    AlertDialog(
        onDismissRequest = { request.answer.complete(null) },
        title = { Text(stringResource(R.string.import_collection_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(request.recipeName)
                (listOf<String?>(null) + request.options).forEach { option ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                            .selectable(selected = selected == option, onClick = { selected = option }),
                    ) {
                        RadioButton(selected = selected == option, onClick = null)
                        Text(option ?: stringResource(R.string.import_collection_none))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { request.answer.complete(CollectionChoice(selected)) }) {
                Text(stringResource(R.string.import_collection_save))
            }
        },
        dismissButton = {
            TextButton(onClick = { request.answer.complete(null) }) {
                Text(stringResource(R.string.processing_cancel))
            }
        },
    )
}
