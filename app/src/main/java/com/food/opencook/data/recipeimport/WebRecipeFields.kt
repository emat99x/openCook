/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.data.recipeimport

import com.food.opencook.data.remote.dto.RecipeDto
import com.food.opencook.util.OvenMode

/**
 * Fills the fork's fields that schema.org has no property for, for recipes read from a web page.
 * Cautious on purpose: whatever the text does not say clearly stays empty.
 */
object WebRecipeFields {

    private val TEMPERATURE = Regex("""(\d{2,3})\s*(?:°\s*C?|Grad)""", RegexOption.IGNORE_CASE)
    private val SENTENCE = Regex("""(?<=[.!?])\s+(?=[A-ZÄÖÜ])""")
    private val OVEN = Regex("""ofen|backrohr|vorheiz|back(en|t)\b|heißluft|umluft|unterhitze|oberhitze""", RegexOption.IGNORE_CASE)
    private val PIECES = Regex("""^\s*\d+\s*(Stück|Stk\.?)\s*$""", RegexOption.IGNORE_CASE)

    fun fill(dto: RecipeDto): RecipeDto {
        // The first sentence that is about the oven; core and liquid temperatures do not count.
        val sentence = dto.recipeInstructions.asSequence()
            .flatMap { it.text.split(SENTENCE).asSequence() }
            .firstOrNull { s ->
                !s.contains("Kerntemperatur", ignoreCase = true) && OVEN.containsMatchIn(s) &&
                    TEMPERATURE.find(s)?.groupValues?.get(1)?.toInt() in 80..300
            }
        return dto.copy(
            openCookOvenTemperature = dto.openCookOvenTemperature
                ?: sentence?.let { TEMPERATURE.find(it)?.groupValues?.get(1)?.toInt() },
            openCookOvenMode = dto.openCookOvenMode ?: sentence?.let(::mode),
            openCookServingsUnit = dto.openCookServingsUnit
                ?: dto.recipeYield?.takeIf { PIECES.matches(it) }?.let { "Stück" },
        )
    }

    private fun mode(s: String): String? {
        val t = s.lowercase()
        return when {
            "heißluft" in t || "umluft" in t -> OvenMode.CONVECTION
            "ober-" in t && "unterhitze" in t || "ober/unterhitze" in t || "oberunterhitze" in t -> OvenMode.TOP_BOTTOM
            "unterhitze" in t -> OvenMode.BOTTOM
            "oberhitze" in t -> OvenMode.TOP
            else -> null
        }?.key
    }
}
