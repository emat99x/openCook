/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.util

import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.data.recipeimport.IngredientLineParser

/**
 * Finds an amount or a unit that ended up in the wrong field ("4-6 Eier" or "EL Öl" as the
 * name) and proposes the line with each part where it belongs. Nothing is changed here.
 */
object IngredientFix {
    private const val NUMBER = """\d+(?:[.,]\d+)?"""

    /** The rest of a range whose lower end is already the amount: "-6 Eier", "bis 6". */
    private val RANGE_REST = Regex("""^\s*(?:[-–]|bis\s)\s*($NUMBER)(?=\s|$)\s*(.*)$""")

    /** An amount at the start of a name. */
    private val LEADING = Regex(
        """^(\d+\s+\d+/\d+|\d+/\d+|$NUMBER(?:\s*[-–]\s*$NUMBER)?|[½¼¾⅓⅔⅛⅜⅝⅞])(.*)$""",
    )

    /** [line] corrected, or null if there is nothing to correct. */
    fun propose(line: IngredientEntity): IngredientEntity? {
        if (line.linkedRecipeId != null) return null
        val fixed = if (line.quantity == null) fromName(line) else beside(line)
        return fixed?.takeIf { it != line && it.name.isNotBlank() }
    }

    /** No amount yet: it may be at the start of the name, with or without a unit. */
    private fun fromName(line: IngredientEntity): IngredientEntity? {
        val name = line.name.trim()
        val match = LEADING.find(name) ?: return unitOnly(line)
        val rest = match.groupValues[2]
        // "7-Kräuter-Mischung" or "3er Pack" are names; "500g Mehl" is an amount.
        val attachedUnit = rest.isNotEmpty() && !rest[0].isWhitespace() &&
            IngredientLineParser.splitUnit(rest).first == null
        if (rest.isBlank() || attachedUnit) return null
        val parsed = IngredientLineParser.parse(name)
        val quantity = parsed.quantity ?: return null
        // Two units ("Dose" in the field and "g" in the name) need a person to decide.
        if (!line.unit.isNullOrBlank() && parsed.unit != null) return null
        if (isUnit(parsed.name)) return null
        return line.copy(
            quantity = quantity,
            quantityMax = parsed.openCookQuantityMax,
            unit = line.unit?.takeIf { it.isNotBlank() } ?: parsed.unit,
            name = parsed.name,
        )
    }

    /** There is an amount: the end of a range or the unit may still be in another field. */
    private fun beside(line: IngredientEntity): IngredientEntity? {
        val inUnit = line.quantityMax == null && line.unit != null && RANGE_REST.matches(line.unit)
        val text = if (inUnit) line.unit!! else line.name
        val range = if (line.quantityMax == null) RANGE_REST.find(text) else null
        if (range == null) return unitOnly(line)
        val amount = Quantities.of(line.quantity!!, range.groupValues[1].replace(',', '.').toDouble())
        val rest = range.groupValues[2].trim()
        val ranged = line.copy(quantity = amount.low, quantityMax = amount.high)
        return if (inUnit) {
            ranged.copy(unit = rest.ifEmpty { null })
        } else {
            val renamed = ranged.copy(name = rest)
            unitOnly(renamed) ?: renamed
        }
    }

    private fun unitOnly(line: IngredientEntity): IngredientEntity? {
        if (!line.unit.isNullOrBlank()) return null
        val (unit, name) = IngredientLineParser.splitUnit(line.name.trim())
        return if (unit == null) null else line.copy(unit = unit, name = name)
    }

    private fun isUnit(word: String): Boolean =
        IngredientLineParser.splitUnit("$word x").first != null
}
