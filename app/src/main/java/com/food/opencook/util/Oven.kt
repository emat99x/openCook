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

import androidx.annotation.StringRes
import com.food.opencook.R

/** How the oven is set. [key] is what gets stored and synced. */
enum class OvenMode(val key: String, @StringRes val label: Int) {
    CONVECTION("convection", R.string.oven_convection),
    TOP_BOTTOM("top_bottom", R.string.oven_top_bottom),
    TOP("top", R.string.oven_top),
    BOTTOM("bottom", R.string.oven_bottom),
    GRILL("grill", R.string.oven_grill),
    ;

    companion object {
        /** Null for none or a value this version doesn't know. */
        fun fromKey(key: String?): OvenMode? = entries.firstOrNull { it.key == key }
    }
}

object OvenText {
    /** "180 °C · Fan"; either part alone; null if neither is set. */
    fun format(temperature: Int?, modeName: String?): String? =
        listOfNotNull(temperature?.takeIf { it > 0 }?.let { "$it °C" }, modeName)
            .joinToString(" · ")
            .ifEmpty { null }
}
