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

package com.food.opencook.util

import com.food.opencook.data.local.entity.RecipeEntity
import java.text.NumberFormat
import kotlin.math.roundToInt

/**
 * Portions may be decimal. `servings` stays the whole number that planner, sync peers and the
 * upstream app understand; `servingsExact` holds the decimal value next to it and only counts
 * while it still rounds to `servings` (an app that doesn't know it may have changed that).
 */
object Portions {
    private const val MAX = 9999.0

    fun whole(value: Double): Int = value.roundToInt().coerceAtLeast(1)

    /** "1,5" or "1.5" → 1.5, at most two decimals; null if there is no positive number. */
    fun parse(text: String): Double? = Numbers.parseQuantity(text)
        ?.let { Math.round(it.coerceAtMost(MAX) * 100.0) / 100.0 }
        ?.takeIf { it > 0 }

    /** In the device's notation: "4", "1,5". */
    fun format(value: Double): String = NumberFormat.getInstance().apply {
        maximumFractionDigits = 2
        isGroupingUsed = false
    }.format(value)
}

val RecipeEntity.portions: Double?
    get() = servings?.let { s -> servingsExact?.takeIf { Portions.whole(it) == s } ?: s.toDouble() }
