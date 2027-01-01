/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.review

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import com.food.opencook.R
import com.food.opencook.data.export.usedRecipes
import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.ui.theme.Spacing

/** The recipes that can be an ingredient of [editedId]: not itself and none that already uses it. */
internal fun linkable(all: List<RecipeWithDetails>, editedId: String): List<RecipeWithDetails> =
    all.filter { candidate ->
        candidate.recipe.id != editedId && !candidate.recipe.name.isNullOrBlank() &&
            usedRecipes(candidate, all).none { it.details.recipe.id == editedId }
    }.sortedBy { it.recipe.name?.lowercase() }

/** Search and pick the recipe to add as an ingredient. */
@Composable
internal fun LinkRecipeDialog(recipes: List<RecipeWithDetails>, onPick: (RecipeWithDetails) -> Unit, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val shown = recipes.filter { it.recipe.name.orEmpty().contains(query.trim(), ignoreCase = true) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.link_recipe)) },
        text = {
            Column {
                CompactTextField(
                    value = query,
                    onValueChange = { query = it },
                    hint = stringResource(R.string.recipes_search_hint),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (shown.isEmpty()) {
                    Text(stringResource(R.string.link_recipe_none), modifier = Modifier.padding(top = Spacing.md))
                }
                LazyColumn(Modifier.heightIn(max = 320.dp).padding(top = Spacing.sm)) {
                    items(shown, key = { it.recipe.id }) { recipe ->
                        Text(
                            recipe.recipe.name.orEmpty(),
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.fillMaxWidth().clickable { onPick(recipe) }.padding(vertical = Spacing.md),
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.processing_cancel)) } },
    )
}

/** Under a linked ingredient: which recipe it stands for. */
@Composable
internal fun LinkedRecipeNote(name: String?) {
    Row(Modifier.padding(top = Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(Spacing.xs))
        Text(
            name?.let { stringResource(R.string.link_recipe_linked, it) } ?: stringResource(R.string.link_recipe_missing),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
}
