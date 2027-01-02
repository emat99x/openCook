/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.food.opencook.R
import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.repository.RecipeRepository
import com.food.opencook.util.IngredientFix
import com.food.opencook.util.Quantities
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** One proposed correction. */
data class IngredientProposal(
    val recipeId: String,
    val recipeName: String,
    val before: IngredientEntity,
    val after: IngredientEntity,
)

@HiltViewModel
class IngredientCheckViewModel @Inject constructor(
    private val repository: RecipeRepository,
) : ViewModel() {
    /** Null while nothing was checked. */
    private val _proposals = MutableStateFlow<List<IngredientProposal>?>(null)
    val proposals = _proposals.asStateFlow()

    fun check() = viewModelScope.launch {
        _proposals.value = repository.getAllRecipesOnce()
            .sortedBy { it.recipe.name?.lowercase() }
            .flatMap { details ->
                details.ingredients.sortedBy { it.position }.mapNotNull { line ->
                    IngredientFix.propose(line)?.let {
                        IngredientProposal(details.recipe.id, details.recipe.name.orEmpty(), line, it)
                    }
                }
            }
    }

    fun apply(picked: List<IngredientProposal>) = viewModelScope.launch {
        _proposals.value = null
        picked.groupBy { it.recipeId }.forEach { (id, own) ->
            val details = repository.getRecipeOnce(id) ?: return@forEach
            // A line that changed since it was shown is left alone.
            val fixed = own.filter { proposal -> proposal.before in details.ingredients }
                .associate { it.before.id to it.after }
            if (fixed.isNotEmpty()) repository.updateIngredients(details, fixed)
        }
    }

    fun dismiss() {
        _proposals.value = null
    }
}

/** More → Experimental features: check every recipe, show the corrections, apply the chosen ones. */
@Composable
internal fun IngredientCheckRow(viewModel: IngredientCheckViewModel = hiltViewModel()) {
    val proposals by viewModel.proposals.collectAsStateWithLifecycle()
    SettingsRow(
        icon = Icons.AutoMirrored.Outlined.Rule,
        title = stringResource(R.string.ingredient_check),
        subtitle = stringResource(R.string.ingredient_check_hint),
        onClick = { viewModel.check() },
    )
    proposals?.let { ProposalDialog(it, onApply = viewModel::apply, onDismiss = viewModel::dismiss) }
}

@Composable
private fun ProposalDialog(
    proposals: List<IngredientProposal>,
    onApply: (List<IngredientProposal>) -> Unit,
    onDismiss: () -> Unit,
) {
    var picked by remember(proposals) { mutableStateOf(emptySet<Int>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.ingredient_check)) },
        text = {
            if (proposals.isEmpty()) {
                Text(stringResource(R.string.ingredient_check_none))
            } else {
                Column {
                    Text(stringResource(R.string.ingredient_check_columns), style = MaterialTheme.typography.bodySmall)
                    ProposalCheck(picked.size == proposals.size, { on ->
                        picked = if (on) proposals.indices.toSet() else emptySet()
                    }) { Text(stringResource(R.string.ingredient_check_all)) }
                    HorizontalDivider()
                    LazyColumn(Modifier.heightIn(max = 360.dp)) {
                        items(proposals.indices.toList()) { i ->
                            val p = proposals[i]
                            ProposalCheck(i in picked, { on -> picked = if (on) picked + i else picked - i }) {
                                Column {
                                    Text(p.recipeName, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        columns(p.before),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text("→ " + columns(p.after), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (proposals.isNotEmpty()) {
                Button(
                    onClick = { onApply(proposals.filterIndexed { i, _ -> i in picked }) },
                    enabled = picked.isNotEmpty(),
                ) { Text(stringResource(R.string.ingredient_check_apply, picked.size)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(if (proposals.isEmpty()) R.string.backup_ok else R.string.processing_cancel))
            }
        },
    )
}

private fun columns(line: IngredientEntity): String = listOf(
    Quantities.format(line.quantity, line.quantityMax),
    line.unit?.takeIf { it.isNotBlank() },
    line.name,
).joinToString("  |  ") { it ?: "–" }

@Composable
private fun ProposalCheck(checked: Boolean, onChange: (Boolean) -> Unit, label: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(value = checked, onValueChange = onChange).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Column(Modifier.padding(start = 12.dp)) { label() }
    }
}
