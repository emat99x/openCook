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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.food.opencook.ui.theme.Spacing

/** A collection folder, drawn in the same three arrangements as the recipe cards. */
@Composable
internal fun RecipeFolderCard(
    name: String,
    count: String,
    layout: RecipeLayout,
    onClick: () -> Unit,
    selected: Boolean = false,
    icon: ImageVector = Icons.Outlined.Folder,
    /** Null for the folder of recipes without a collection, which cannot be marked. */
    onLongClick: (() -> Unit)? = null,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardDefaults.shape)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .semantics { this.selected = selected },
        border = if (selected) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        when (layout) {
            RecipeLayout.LIST -> Row(verticalAlignment = Alignment.CenterVertically) {
                FolderImage(icon, Modifier.size(72.dp), iconSize = 36.dp)
                FolderText(name, count, Modifier.weight(1f))
            }
            RecipeLayout.COMPACT -> Column {
                FolderImage(icon, Modifier.fillMaxWidth().height(105.dp), iconSize = 52.dp)
                // Always two lines, so the tiles of a grid row end at the same height.
                FolderText(name, count, minTitleLines = 2)
            }
            RecipeLayout.PHOTO -> Column {
                FolderImage(icon, Modifier.fillMaxWidth().height(150.dp), iconSize = 72.dp)
                FolderText(name, count)
            }
        }
    }
}

@Composable
private fun FolderImage(icon: ImageVector, modifier: Modifier, iconSize: Dp) {
    Box(
        modifier.background(MaterialTheme.colorScheme.surfaceContainerHighest),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun FolderText(name: String, count: String, modifier: Modifier = Modifier, minTitleLines: Int = 1) {
    Column(modifier.padding(Spacing.md)) {
        Text(
            name,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            minLines = minTitleLines,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            count,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}
