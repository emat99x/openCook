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

package com.food.opencook.ui.review

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.food.opencook.R
import com.food.opencook.ui.theme.Spacing
import com.food.opencook.util.OvenMode

private val TEMPERATURE_PRESETS = listOf("150", "180", "200")

/** Typed entry of a duration, next to the preset chips. */
@Composable
internal fun HoursMinutesFields(totalMinutes: Int, onChange: (Int) -> Unit) {
    fun hoursOf(total: Int) = (total / 60).takeIf { it > 0 }?.toString().orEmpty()
    fun minutesOf(total: Int) = (total % 60).takeIf { it > 0 }?.toString().orEmpty()
    fun total(h: String, m: String) = (h.toIntOrNull() ?: 0) * 60 + (m.toIntOrNull() ?: 0)

    var hours by remember { mutableStateOf(hoursOf(totalMinutes)) }
    var minutes by remember { mutableStateOf(minutesOf(totalMinutes)) }
    // Only follow outside changes, so typing "90" minutes isn't rearranged half-way.
    LaunchedEffect(totalMinutes) {
        if (total(hours, minutes) != totalMinutes) {
            hours = hoursOf(totalMinutes)
            minutes = minutesOf(totalMinutes)
        }
    }

    Row(
        Modifier.fillMaxWidth().padding(top = Spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        NumberField(hours, stringResource(R.string.time_hours), Modifier.weight(1f)) {
            hours = it
            onChange(total(it, minutes))
        }
        NumberField(minutes, stringResource(R.string.time_minutes), Modifier.weight(1f)) {
            minutes = it
            onChange(total(hours, it))
        }
    }
}

/** Oven temperature and mode. Both start unselected; tapping the selected chip clears it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun OvenFields(
    temperature: String,
    onTemperature: (String) -> Unit,
    mode: String,
    onMode: (String) -> Unit,
) {
    Text(stringResource(R.string.oven_title), style = MaterialTheme.typography.titleSmall)
    NumberField(temperature, stringResource(R.string.oven_temperature), Modifier.width(180.dp), onTemperature)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        FilterChip(
            selected = temperature.isEmpty(),
            onClick = { onTemperature("") },
            label = { Text(stringResource(R.string.wizard_time_none)) },
        )
        TEMPERATURE_PRESETS.forEach { preset ->
            FilterChip(
                selected = temperature == preset,
                onClick = { onTemperature(if (temperature == preset) "" else preset) },
                label = { Text("$preset °C") },
            )
        }
    }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
        modifier = Modifier.padding(top = Spacing.xs),
    ) {
        OvenMode.entries.forEach { option ->
            FilterChip(
                selected = mode == option.key,
                onClick = { onMode(if (mode == option.key) "" else option.key) },
                label = { Text(stringResource(option.label)) },
            )
        }
    }
}

@Composable
private fun NumberField(value: String, label: String, modifier: Modifier, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> if (v.length <= 3 && v.all(Char::isDigit)) onChange(v) },
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = modifier,
    )
}
