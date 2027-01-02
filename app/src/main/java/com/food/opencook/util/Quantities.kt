/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.util

/** An amount, or a range of amounts ("4-6"): [low] to [high]; [high] is null for a single one. */
data class Quantity(val low: Double?, val high: Double? = null)

object Quantities {
    private val RANGE = Regex("""^(\d+(?:\.\d+)?)\s*[-–]\s*(\d+(?:\.\d+)?)$""")

    /** A range of two numbers, in ascending order; equal ends are one amount. */
    fun of(a: Double, b: Double): Quantity =
        if (a == b) Quantity(a) else Quantity(minOf(a, b), maxOf(a, b))

    /** What an amount field holds: "4", "1,5", "4-6"; anything else has no amount. */
    fun parse(text: String): Quantity {
        val t = TextFold.digits(text.trim()).replace(',', '.')
        val match = RANGE.find(t) ?: return Quantity(t.toDoubleOrNull())
        return of(match.groupValues[1].toDouble(), match.groupValues[2].toDouble())
    }

    /** "4", "4-6" or null; [number] writes one number. */
    fun format(low: Double?, high: Double?, number: (Double) -> String? = Numbers::formatQuantity): String? {
        if (low == null) return null
        val first = number(low) ?: return null
        return if (high == null || high <= low) first else "$first-${number(high)}"
    }
}
