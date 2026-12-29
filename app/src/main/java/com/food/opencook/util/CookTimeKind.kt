/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.util

/** What the cooking time is called: by what the recipe says about the oven. */
enum class CookTimeKind {
    COOK, BAKE, GRILL;

    companion object {
        fun of(ovenTemperature: Int?, ovenMode: String?): CookTimeKind = when {
            OvenMode.fromKey(ovenMode) == OvenMode.GRILL -> GRILL
            OvenMode.fromKey(ovenMode) != null || (ovenTemperature ?: 0) > 0 -> BAKE
            else -> COOK
        }
    }
}
