/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.backup.RecipeDtoEncoder
import com.food.opencook.data.export.scaledTo
import com.food.opencook.data.export.times
import com.food.opencook.data.export.usedRecipes
import com.food.opencook.data.export.withSubRecipes
import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.data.local.entity.RecipeEntity
import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.data.remote.mapper.toMappedRecipe
import com.food.opencook.ui.settings.megabytes
import com.food.opencook.util.portions
import org.junit.Assert.assertEquals
import org.junit.Test

class ForkSubRecipeTest {

    private fun recipe(id: String, servings: Int?, vararg lines: Triple<Double?, String, String?>) = RecipeWithDetails(
        recipe = RecipeEntity(id = id, name = id, servings = servings, createdAt = 1, updatedAt = 1),
        ingredients = lines.mapIndexed { i, (quantity, name, link) ->
            IngredientEntity("$id-$i", id, i, quantity, if (link == null) "g" else "servings", name, linkedRecipeId = link)
        },
        instructions = emptyList(),
        images = emptyList(),
        nutrition = null,
    )

    // A dish for 4 uses 2 of the sauce's 4 portions; the sauce uses 1 of the stock's 2.
    private val stock = recipe("stock", 2, Triple(500.0, "water", null))
    private val sauce = recipe("sauce", 4, Triple(1000.0, "milk", null), Triple(1.0, "stock", "stock"))
    private val dish = recipe("dish", 4, Triple(250.0, "pasta", null), Triple(2.0, "sauce", "sauce"))
    private val all = listOf(stock, sauce, dish)

    private fun amounts(r: RecipeWithDetails) = r.ingredients.map { it.name to it.quantity }

    @Test
    fun shoppingTakesTheIngredientsOfEveryLevel() {
        assertEquals(
            listOf("pasta" to 250.0, "milk" to 500.0, "water" to 125.0),
            amounts(withSubRecipes(dish, all)),
        )
        assertEquals(
            listOf("pasta" to 500.0, "milk" to 1000.0, "water" to 250.0),
            amounts(withSubRecipes(dish, all, 2.0)),
        )
    }

    @Test
    fun printingUsesTheChosenPortionsAllTheWayDown() {
        assertEquals(listOf("pasta" to 500.0, "sauce" to 4.0), amounts(dish.scaledTo(8.0)))
        val used = usedRecipes(dish, all, 2.0).map { it.details.times(it.factor) }
        assertEquals(listOf("sauce", "stock"), used.map { it.recipe.id })
        assertEquals(listOf(4.0, 1.0), used.map { it.recipe.portions })
        assertEquals(listOf("milk" to 1000.0, "stock" to 1.0), amounts(used[0]))
        assertEquals(listOf("water" to 250.0), amounts(used[1]))
    }

    @Test
    fun anAmountInAnotherUnitTakesTheWholeRecipeOnce() {
        val line = dish.ingredients[1].copy(quantity = 200.0, unit = "g")
        val linked = dish.copy(ingredients = listOf(dish.ingredients[0], line))
        assertEquals(
            listOf("pasta" to 250.0, "milk" to 1000.0, "water" to 250.0),
            amounts(withSubRecipes(linked, all)),
        )
    }

    @Test
    fun aCircleOfLinksEnds() {
        val a = recipe("a", 1, Triple(1.0, "b", "b"))
        val b = recipe("b", 1, Triple(1.0, "a", "a"))
        assertEquals(listOf("a" to 1.0), amounts(withSubRecipes(a, listOf(a, b))))
        assertEquals(listOf("b"), usedRecipes(a, listOf(a, b)).map { it.details.recipe.id })
    }

    @Test
    fun aRecipeImportedAnewIsFoundByName() {
        val again = sauce.copy(recipe = sauce.recipe.copy(id = "other"))
        assertEquals("milk", withSubRecipes(dish, listOf(stock, again)).ingredients[1].name)
        // Gone for good: the line stays as it is.
        assertEquals("sauce", withSubRecipes(dish, listOf(dish)).ingredients[1].name)
    }

    @Test
    fun theLinkSurvivesExportAndImport() {
        val back = RecipeDtoEncoder.encode(dish, imageRef = null).toMappedRecipe(null, now = 0)
        assertEquals(listOf(null, "sauce"), back.ingredients.map { it.linkedRecipeId })
    }

    @Test
    fun updateSizeIsRounded() {
        assertEquals(98, megabytes(97_890_902))
    }
}
