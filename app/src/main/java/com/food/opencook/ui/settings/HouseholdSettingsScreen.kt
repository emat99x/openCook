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

package com.food.opencook.ui.settings

import com.food.opencook.ui.components.ForkDangerFill
import androidx.compose.ui.graphics.Color
import com.food.opencook.ui.components.forkDangerText
import com.food.opencook.ui.components.ForkStepButton
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.TextButton
import android.content.ClipData
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.R
import com.food.opencook.data.settings.ContentLanguages
import com.food.opencook.ui.mealplan.MealPlanSlots
import com.food.opencook.ui.theme.Spacing
import com.food.opencook.util.MealTypes
import kotlinx.coroutines.launch

/** Who this phone cooks with: the household's identity, size, and the way out. */
@Composable
fun HouseholdSettingsScreen(
    onBack: () -> Unit,
    onOpenSync: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val plannedMeals by viewModel.plannedMeals.collectAsStateWithLifecycle()
    val multiDishMeals by viewModel.multiDishMeals.collectAsStateWithLifecycle()
    val autoPlan by viewModel.autoPlan.collectAsStateWithLifecycle()
    var showLeaveConfirm by remember { mutableStateOf(false) }
    var showMealsDialog by remember { mutableStateOf(false) }

    if (showMealsDialog) {
        PlannedMealsDialog(
            planned = plannedMeals,
            onTogglePlanned = viewModel::setMealPlanned,
            multiDish = multiDishMeals,
            onMultiDish = viewModel::setMultiDishMeals,
            onDismiss = { showMealsDialog = false },
        )
    }
    if (showLeaveConfirm) {
        AlertDialog(
            onDismissRequest = { showLeaveConfirm = false },
            title = { Text(stringResource(R.string.settings_leave_confirm_title)) },
            text = { Text(stringResource(R.string.settings_leave_confirm_text)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLeaveConfirm = false
                        viewModel.leaveHousehold()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ForkDangerFill, contentColor = Color.White),
                ) { Text(stringResource(R.string.settings_household_leave)) }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveConfirm = false }) {
                    Text(stringResource(R.string.processing_cancel))
                }
            },
        )
    }

    SettingsSubScreen(stringResource(R.string.settings_general), onBack) {
        val joined = state.householdCode.isNotBlank()
        if (!joined) {
            SettingsRow(
                icon = Icons.Outlined.Sync,
                title = stringResource(R.string.settings_sync_section),
                subtitle = stringResource(R.string.connect_current),
                onClick = onOpenSync,
                showChevron = true,
            )
        }
        if (joined) {
            SettingsRow(
                icon = Icons.Outlined.Home,
                title = state.householdName.ifBlank { "—" },
                subtitle = stringResource(R.string.settings_household_hint),
            )
            val clipboard = LocalClipboard.current
            val scope = rememberCoroutineScope()
            val context = LocalContext.current
            val copied = stringResource(R.string.settings_household_code_copied)
            SettingsRow(
                icon = Icons.Outlined.Key,
                title = stringResource(R.string.settings_household_code_label),
                subtitle = state.householdCode,
                onClick = {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("openCook", state.householdCode)))
                    }
                    Toast.makeText(context, copied, Toast.LENGTH_SHORT).show()
                },
            )
        }
        SettingsRow(
            icon = Icons.Outlined.Group,
            title = stringResource(R.string.settings_household_size_label),
            subtitle = stringResource(R.string.settings_household_size_hint),
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    ForkStepButton(
                        "−",
                        onClick = { viewModel.setHouseholdSize(state.householdSize - 1) },
                        enabled = state.householdSize > 1,
                    )
                    Text("${state.householdSize}", style = MaterialTheme.typography.titleMedium)
                    ForkStepButton("+", onClick = { viewModel.setHouseholdSize(state.householdSize + 1) })
                }
            },
        )
        // The subtitle is the answer to "what does my week look like?" — listing the
        // active meals in order of the day beats a generic hint here.
        val mealLabels = plannedMeals.map { stringResource(MealPlanSlots.shortLabelRes(it)) }
        SettingsRow(
            icon = Icons.Outlined.Restaurant,
            title = stringResource(R.string.household_planned_meals),
            subtitle = mealLabels.joinToString(" · "),
            onClick = { showMealsDialog = true },
            showChevron = true,
        )
        SettingsRow(
            icon = Icons.Outlined.AutoAwesome,
            title = stringResource(R.string.household_auto_plan),
            subtitle = stringResource(R.string.household_auto_plan_hint),
            onClick = { viewModel.setAutoPlan(!autoPlan) },
            trailing = { Switch(checked = autoPlan, onCheckedChange = viewModel::setAutoPlan) },
        )
        ForkWebTagRow()
        ForkWhatsNewRow()
        if (joined) {
            SettingsRow(
                icon = Icons.AutoMirrored.Outlined.Logout,
                title = stringResource(R.string.settings_household_leave),
                subtitle = stringResource(R.string.settings_household_leave_hint),
                tint = forkDangerText(),
                onClick = { showLeaveConfirm = true },
            )
        }
    }
}

/** Human label for a content-language code (null = follow the device's system language). */
@Composable
fun contentLanguageLabel(code: String?): String = when (code) {
    null, "" -> stringResource(R.string.settings_content_language_system)
    "de" -> stringResource(R.string.lang_german)
    "en" -> stringResource(R.string.lang_english)
    "fr" -> stringResource(R.string.lang_french)
    "es" -> stringResource(R.string.lang_spanish)
    "ar" -> stringResource(R.string.lang_arabic)
    else -> code.uppercase()
}

/**
 * Which meals of the day the household plans at all. Everything planned feeds the shopping
 * list — there is deliberately no second switch for that: planning a breakfast and then not
 * wanting its ingredients in the house is not a real case, and the extra control would have
 * doubled the width and the reading of every row here.
 *
 * The week planner shows only these meals. Switching one off never deletes existing
 * entries — dishes already planned in it stay visible below the day.
 */
@Composable
private fun PlannedMealsDialog(
    planned: List<String>,
    onTogglePlanned: (String, Boolean) -> Unit,
    multiDish: Boolean,
    onMultiDish: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.household_planned_meals)) },
        text = {
            Column {
                MealTypes.KEYS.forEach { slot ->
                    val isPlanned = slot in planned
                    // The last active meal can't be switched off — an empty planner has
                    // nothing to show, and the user's way out is to pick a different one first.
                    val canUncheck = !isPlanned || planned.size > 1
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(enabled = canUncheck) { onTogglePlanned(slot, !isPlanned) }
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        Checkbox(
                            checked = isPlanned,
                            onCheckedChange = { onTogglePlanned(slot, it) },
                            enabled = canUncheck,
                            // The last meal stays in the accent colour although it is locked.
                            colors = CheckboxDefaults.colors(
                                checkedColor = MaterialTheme.colorScheme.primary,
                                disabledCheckedColor = MaterialTheme.colorScheme.primary,
                            ),
                        )
                        Text(stringResource(MealTypes.labelRes(slot)), Modifier.weight(1f))
                    }
                }
                Text(
                    stringResource(R.string.household_planned_meals_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = Spacing.sm),
                )
                // The occasional second dish (guests, a side) — opt-in, so the everyday plan
                // doesn't grow an "add another" offer on every meal. It shapes the same thing
                // as the checkboxes above (what a meal can hold), hence the same dialog.
                HorizontalDivider(Modifier.padding(vertical = Spacing.md))
                Row(
                    Modifier.fillMaxWidth().clickable { onMultiDish(!multiDish) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    Text(stringResource(R.string.household_multi_dish), Modifier.weight(1f))
                    Switch(checked = multiDish, onCheckedChange = onMultiDish)
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text(stringResource(R.string.action_ok)) }
        },
    )
}

/** Picker for the household-wide recipe content language. */
@Composable
internal fun ContentLanguageDialog(current: String?, onPick: (String?) -> Unit, onDismiss: () -> Unit) {
    // "Follow system" (null) plus every bundled content language — single source of truth in
    // SettingsRepository.CONTENT_LANGUAGES, the same list LocalizedLists loads its lexicons from.
    val codes: List<String?> = listOf(null) + ContentLanguages.CODES
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_content_language)) },
        text = {
            Column {
                Text(
                    stringResource(R.string.settings_content_language_hint),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = Spacing.sm),
                )
                codes.forEach { code ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onPick(code) }
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                    ) {
                        RadioButton(selected = current == code, onClick = { onPick(code) })
                        Text(contentLanguageLabel(code))
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.processing_cancel)) }
        },
    )
}
