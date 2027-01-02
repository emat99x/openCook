/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.ui.recipeimport

import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import com.food.opencook.ui.theme.Spacing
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
data class CollectionChoice(val collection: String?, val tags: List<String> = emptyList())

class CollectionRequest(
    val recipeName: String,
    val options: List<String>,
    val suggested: String?,
    /** The page's tags on offer; none is taken unless picked. */
    val tags: List<String> = emptyList(),
) {
    val answer = CompletableDeferred<CollectionChoice?>()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ForkCollectionDialog(viewModel: ImportViewModel) {
    val pending by viewModel.collectionRequest.collectAsStateWithLifecycle()
    val request = pending ?: return
    var selected by remember(request) { mutableStateOf(request.suggested) }
    var tags by remember(request) { mutableStateOf(emptySet<String>()) }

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
                if (request.tags.isNotEmpty()) {
                    Text(
                        stringResource(R.string.import_tags_title),
                        style = MaterialTheme.typography.titleSmall,
                        modifier = Modifier.padding(top = Spacing.md),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                        request.tags.forEach { tag ->
                            FilterChip(
                                selected = tag in tags,
                                onClick = { tags = if (tag in tags) tags - tag else tags + tag },
                                label = { Text(tag) },
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { request.answer.complete(CollectionChoice(selected, request.tags.filter { it in tags })) }) {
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
