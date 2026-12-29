/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.review

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.food.opencook.R
import com.food.opencook.util.CookTimeKind

/** Label of the time field: "Cook time", "Baking time" or "Grilling time". */
@Composable
internal fun cookTimeLabel(ovenTemperature: String, ovenMode: String): String = stringResource(
    when (CookTimeKind.of(ovenTemperature.toIntOrNull(), ovenMode)) {
        CookTimeKind.COOK -> R.string.review_cook_time
        CookTimeKind.BAKE -> R.string.review_bake_time
        CookTimeKind.GRILL -> R.string.review_grill_time
    },
)
