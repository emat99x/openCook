/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.export

import com.food.opencook.util.ServingsUnit
import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.util.Numbers
import com.food.opencook.util.Portions
import com.food.opencook.util.portions

/*
 * Recipes as ingredients of other recipes. The line's amount is meant in the linked recipe's own
 * portion unit ("2 servings of Béchamel"); without portions it counts how often the recipe is made.
 * A "factor" multiplies the stored amounts of a recipe.
 */

/** A recipe that another one uses, and the factor for all its uses together. */
data class UsedRecipe(val details: RecipeWithDetails, val factor: Double)

/** The recipe this line links to: by id, else by name (e.g. after it was imported anew). */
fun IngredientEntity.linkedIn(all: List<RecipeWithDetails>): RecipeWithDetails? {
    val id = linkedRecipeId ?: return null
    return all.firstOrNull { it.recipe.id == id }
        ?: all.firstOrNull { it.recipe.name?.trim().equals(name.trim(), ignoreCase = true) }
}

private val RecipeWithDetails.basePortions: Double? get() = recipe.portions?.takeIf { it > 0 }

/** The factor for [sub] as used by [line] of a recipe that is itself multiplied by [factor]. */
fun subFactor(line: IngredientEntity, sub: RecipeWithDetails, factor: Double): Double {
    val amount = line.quantityMax ?: line.quantity ?: return factor
    val unit = line.unit?.trim().orEmpty()
    val base = sub.basePortions
    return when {
        // A bare number counts whole recipes: "2 pizza dough".
        unit.isEmpty() -> amount * factor
        base == null -> if (unit == "×") amount * factor else factor
        ServingsUnit.custom(unit)?.lowercase() == ServingsUnit.custom(sub.recipe.servingsUnit)?.lowercase() ->
            amount * factor / base
        // "200 g tomato sauce": how much of the recipe that is can't be told, so all of it.
        else -> factor
    }
}

/** The portions [sub] is needed in, or null if it has none to set. */
fun subPortions(line: IngredientEntity, sub: RecipeWithDetails, factor: Double): Double? =
    sub.basePortions?.let { it * subFactor(line, sub, factor) }

/** Every recipe [root] uses, directly or further down, once each and in order of appearance. */
fun usedRecipes(root: RecipeWithDetails, all: List<RecipeWithDetails>, factor: Double = 1.0): List<UsedRecipe> {
    val used = LinkedHashMap<String, UsedRecipe>()
    fun visit(recipe: RecipeWithDetails, f: Double, path: Set<String>) {
        recipe.ingredients.sortedBy { it.position }.forEach { line ->
            val sub = line.linkedIn(all) ?: return@forEach
            val id = sub.recipe.id
            if (id in path) return@forEach // a circle of links ends here
            val own = subFactor(line, sub, f)
            used[id] = UsedRecipe(sub, own + (used[id]?.factor ?: 0.0))
            visit(sub, own, path + id)
        }
    }
    visit(root, factor, setOf(root.recipe.id))
    return used.values.toList()
}

/** This recipe with all amounts (and portions) multiplied by [factor]. */
fun RecipeWithDetails.times(factor: Double): RecipeWithDetails {
    val portions = basePortions?.let { Math.round(it * factor * 100.0) / 100.0 }
    return copy(
        recipe = if (portions == null) recipe else recipe.copy(servings = Portions.whole(portions), servingsExact = portions),
        ingredients = ingredients.map { it.copy(quantity = Numbers.scaleQuantity(it.quantity, factor), quantityMax = Numbers.scaleQuantity(it.quantityMax, factor)) },
    )
}

/**
 * [root] multiplied by [factor], with every linked recipe replaced by its ingredients: what has to
 * be bought. The result keeps the root's id, so the list knows which dish it belongs to.
 */
fun withSubRecipes(root: RecipeWithDetails, all: List<RecipeWithDetails>, factor: Double = 1.0): RecipeWithDetails {
    fun lines(recipe: RecipeWithDetails, f: Double, path: Set<String>): List<IngredientEntity> =
        recipe.ingredients.sortedBy { it.position }.flatMap { line ->
            val sub = line.linkedIn(all)
            if (sub == null || sub.recipe.id in path || sub.ingredients.isEmpty()) {
                listOf(line.copy(quantity = Numbers.scaleQuantity(line.quantity, f), quantityMax = Numbers.scaleQuantity(line.quantityMax, f)))
            } else {
                lines(sub, subFactor(line, sub, f), path + sub.recipe.id)
            }
        }
    val all2 = lines(root, factor, setOf(root.recipe.id))
    return root.copy(ingredients = all2.mapIndexed { i, line -> line.copy(position = i) })
}
