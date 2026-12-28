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

/**
 * The word behind a recipe's servings number ("12 pieces" instead of "12 servings"). Only the
 * word is free text — the number stays numeric, so scaling and planning work unchanged.
 * A null unit means the localized default.
 */
object ServingsUnit {

    /** Longest word the editor accepts. */
    const val MAX_LENGTH = 24

    private val NUMBER_AND_WORD = Regex("""^\s*(\d{1,3})\s+(\p{L}[\p{L}\p{M}.\-]*)\s*$""")

    // Words that only say "portions" or "persons": shown as the localized default, so that
    // a recipe doesn't read "Personen" where the next one reads "Portionen".
    private const val GENERIC =
        "persons?|personen|people|portions?|portionen|port\\.|servings?|serves|personnes?|" +
            "personas?|raciones|raci[óo]n|porciones|porci[óo]n|أشخاص|حصص|شخص|حصة"

    private val GENERIC_WORD = Regex("(?:$GENERIC)", RegexOption.IGNORE_CASE)

    /** A yield that is nothing but a number or range of people: "4", "für 4-6 Personen". */
    private val PLAIN_YIELD = Regex(
        """\s*(?:(?:für|for|serves|pour|para)\s+)?(\d{1,3}(?:\s*[-–]\s*\d{1,3})?)\s*(?:$GENERIC)?\.?\s*""",
        RegexOption.IGNORE_CASE,
    )

    /** [unit] if it is a word of its own ("pieces"), null if it just means portions. */
    fun custom(unit: String?): String? =
        unit?.trim()?.takeIf { it.isNotEmpty() && !GENERIC_WORD.matches(it) }

    /**
     * How a recipe states its yield. An own [unit] goes with the number; a [recipeYield] that
     * only counts people is rewritten with the [defaultTemplate]; one that says more
     * ("1 Springform (26 cm)") stays as it is. Null if nothing is known.
     */
    fun describe(portions: Double?, unit: String?, recipeYield: String?, defaultTemplate: String): String? {
        val count = portions?.takeIf { it > 0 }?.let(Portions::format)
        val own = custom(unit)
        if (own != null && count != null) return "$count $own"
        val text = recipeYield?.trim()?.takeIf { it.isNotEmpty() }
            ?: return count?.let { defaultTemplate.format(it) }
        val number = PLAIN_YIELD.matchEntire(TextFold.digits(text))?.groupValues?.get(1) ?: return text
        val range = number.any { it == '-' || it == '–' }
        return defaultTemplate.format(if (range) number else count ?: number)
    }

    /** What to save for the editor's [input]: null when untouched, blank or just the [default]. */
    fun toStored(input: String?, default: String): String? =
        input?.trim()?.takeIf { it.isNotEmpty() && !it.equals(default, ignoreCase = true) }

    /**
     * The word of an imported yield such as "12 pieces", so editing that recipe keeps it.
     * Only for a plain "number word" whose number is the recipe's own [servings]; anything
     * richer ("4-6 servings", "1 Springform (26 cm)") yields null.
     */
    fun fromYield(recipeYield: String?, servings: Int?): String? {
        val match = NUMBER_AND_WORD.find(TextFold.digits(recipeYield ?: return null)) ?: return null
        val (number, word) = match.destructured
        return word.takeIf { number.toInt() == servings && it.length <= MAX_LENGTH }
    }

    /** "12 pieces" with an own [unit], else the localized [defaultTemplate] ("%1$s servings"). */
    fun format(count: String, unit: String?, defaultTemplate: String): String =
        custom(unit)?.let { "$count $it" } ?: defaultTemplate.format(count)
}
