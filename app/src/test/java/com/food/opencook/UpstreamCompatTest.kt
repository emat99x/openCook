/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.local.entity.RecipeEntity
import com.food.opencook.data.recipeimport.RecipeBundle
import com.food.opencook.data.remote.mapper.toMappedRecipe
import kotlinx.serialization.json.Json
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The files under resources/upstream were written by the unchanged code of the original app
 * (oliexdev/openCook, commit e4616fa). This version must keep reading them completely.
 */
class UpstreamCompatTest {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }

    private fun read(name: String) =
        RecipeBundle.read(javaClass.classLoader!!.getResourceAsStream("upstream/$name")!!.readBytes(), json)

    private fun check(r: RecipeEntity) {
        assertEquals("Dünn und golden.", r.description)
        assertEquals("4 Portionen", r.recipeYield)
        assertEquals(4, r.servings)
        assertEquals("Omas Küche", r.cookbook)
        assertEquals("PT10M", r.prepTime)
        assertEquals("PT1H20M", r.cookTime)
        assertEquals("PT90M", r.totalTime)
        assertNull(r.servingsUnit)
        assertNull(r.servingsExact)
        assertNull(r.ovenTemperature)
        assertNull(r.ovenMode)
    }

    @Test
    fun singleRecipeFileOfTheOriginalApp() {
        val out = read("single.json").single().dto.toMappedRecipe(null, now = 0)
        check(out.recipe)
        assertEquals("up-1", out.recipe.id)
        assertEquals("https://example.org/p", out.recipe.sourceUrl)
        assertEquals(listOf("Mehl", "Salz"), out.ingredients.map { it.name })
        assertEquals(listOf(250.0, null), out.ingredients.map { it.quantity })
        assertEquals(listOf(null, null), out.ingredients.map { it.section })
        assertEquals(listOf("Alles verrühren."), out.instructions.map { it.text })
    }

    @Test
    fun backupOfTheOriginalApp() {
        val read = read("backup.zip")
        assertEquals(listOf("Pfannkuchen", "Palatschinken"), read.map { it.dto.name })
        assertArrayEquals(byteArrayOf(1, 2, 3), read[1].imageBytes)
        read.forEach { check(it.dto.copy(image = emptyList()).toMappedRecipe(null, now = 0).recipe) }
    }
}
