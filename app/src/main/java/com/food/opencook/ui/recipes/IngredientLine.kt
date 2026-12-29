/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.recipes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.food.opencook.ui.theme.Spacing

/** Height of the letters' middle above the baseline, as a share of the font size. */
private const val TEXT_MIDDLE = 0.33f

/**
 * Bullet (or check) and ingredient. The mark is placed from the text's baseline, so it sits in
 * the middle of the letters of the first line, whatever the line height or font size.
 */
@Composable
internal fun IngredientLine(text: String, done: Boolean) {
    val style = MaterialTheme.typography.bodyLarge
    val middle = with(LocalDensity.current) { (style.fontSize * TEXT_MIDDLE).roundToPx() }
    Row {
        Box(
            Modifier.alignBy { it.measuredHeight / 2 + middle }.padding(end = Spacing.sm).size(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (done) {
                DoneCheck(Modifier.size(22.dp))
            } else {
                Box(Modifier.size(6.dp).background(MaterialTheme.colorScheme.onSurface, CircleShape))
            }
        }
        // Larger text: you read ingredients from an arm's length while cooking.
        Text(
            text,
            style = style,
            color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.alignByBaseline(),
        )
    }
}
