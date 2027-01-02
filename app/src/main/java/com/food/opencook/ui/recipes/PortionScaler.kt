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

import com.food.opencook.ui.components.ForkStepButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.food.opencook.ui.review.CompactTextField
import com.food.opencook.util.Portions

/** The portions the recipe is shown for: step with −/+ or type a number, decimals allowed. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PortionScaler(label: String, value: Double, unit: String, onChange: (Double) -> Unit) {
    var text by remember { mutableStateOf(Portions.format(value)) }
    val focus = LocalFocusManager.current
    // Follow changes from the buttons, but leave the typing alone ("1," on the way to "1,5").
    LaunchedEffect(value) { if (Portions.parse(text) != value) text = Portions.format(value) }
    // Wraps on a narrow screen or with large text instead of squeezing the unit.
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        ForkStepButton("−", onClick = { onChange(value - 1) }, enabled = value > 1)
        CompactTextField(
            value = text,
            onValueChange = { v ->
                if (v.length <= 7) {
                    text = v
                    Portions.parse(v)?.let(onChange)
                }
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
            modifier = Modifier.width(64.dp).onFocusChanged { if (!it.isFocused) text = Portions.format(value) },
        )
        ForkStepButton("+", onClick = { onChange(value + 1) })
        Text(unit, style = MaterialTheme.typography.titleMedium)
    }
}
