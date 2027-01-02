/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.components

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

/** Every −/+ button in the app: round, outlined, not filled. */
@Composable
fun ForkStepButton(sign: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedIconButton(onClick = onClick, enabled = enabled, modifier = modifier.size(36.dp)) {
        Text(sign, style = MaterialTheme.typography.titleLarge)
    }
}

/** The intense red of "Leave household" and swipe-to-delete, independent of the accent colour. */
val ForkDangerFill = Color(0xFFD50000)

/** The same red for text and icons; lighter on a dark background so it stays readable. */
@Composable
fun forkDangerText(): Color =
    if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) Color(0xFFFF5449) else ForkDangerFill

/** The confirm button of every "delete?" dialog: strong red, whatever the accent colour. */
@Composable
fun ForkDangerButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = ForkDangerFill, contentColor = Color.White),
    ) { Text(text) }
}
