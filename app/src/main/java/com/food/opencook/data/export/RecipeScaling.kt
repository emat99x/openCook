/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.export

import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.util.Numbers
import com.food.opencook.util.Portions
import com.food.opencook.util.portions

/** The recipe with amounts for [servings] portions; unchanged if it has no portions to scale. */
fun RecipeWithDetails.scaledTo(servings: Double?): RecipeWithDetails {
    val base = recipe.portions
    if (servings == null || servings <= 0 || base == null || base <= 0) return this
    val factor = Numbers.scaleFor(base, servings)
    return copy(
        recipe = recipe.copy(servings = Portions.whole(servings), servingsExact = servings),
        ingredients = ingredients.map { it.copy(quantity = Numbers.scaleQuantity(it.quantity, factor), quantityMax = Numbers.scaleQuantity(it.quantityMax, factor)) },
    )
}
