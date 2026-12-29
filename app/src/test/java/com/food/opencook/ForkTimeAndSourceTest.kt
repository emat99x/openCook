/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.recipeimport.RecipeBundle
import com.food.opencook.data.remote.mapper.toMappedRecipe
import com.food.opencook.util.CookTimeKind
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.GZIPOutputStream

class ForkTimeAndSourceTest {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }

    private fun read(src: String, vararg steps: String) = ByteArrayOutputStream().also { out ->
        val list = steps.joinToString(",") { """{"txt":"$it"}""" }
        GZIPOutputStream(out).use {
            it.write("""{"nm":"Probe","src":"$src","ing":[{"qnt":"1","nm":"Ei"}],"stps":[$list]}""".encodeToByteArray())
        }
    }.toByteArray().let { RecipeBundle.read(it, json).single().dto.toMappedRecipe(null, 0) }

    @Test
    fun cookingTimeIsNamedByTheOven() {
        assertEquals(CookTimeKind.COOK, CookTimeKind.of(null, null))
        assertEquals(CookTimeKind.BAKE, CookTimeKind.of(180, null))
        assertEquals(CookTimeKind.BAKE, CookTimeKind.of(null, "convection"))
        assertEquals(CookTimeKind.GRILL, CookTimeKind.of(220, "grill"))
    }

    @Test
    fun aSourceStepMovesToTheSourceField() {
        val out = read("", "Kneten.", "Quelle: Oma Erna")
        assertEquals("Oma Erna", out.recipe.sourceUrl)
        assertEquals(listOf("Kneten."), out.instructions.map { it.text })
    }

    @Test
    fun aSourceAtTheEndOfAStepIsCutOff() {
        val out = read("", "Backen. (Quelle: www.example.org/brot)")
        assertEquals("https://www.example.org/brot", out.recipe.sourceUrl)
        assertEquals(listOf("Backen."), out.instructions.map { it.text })
    }

    @Test
    fun anotherKnownSourceKeepsTheStep() {
        val out = read("Buch", "Quelle: Oma")
        assertEquals("Buch", out.recipe.sourceUrl)
        assertEquals(listOf("Quelle: Oma"), out.instructions.map { it.text })
        assertNull(read("", "Aus der Wasserquelle: schöpfen.").recipe.sourceUrl)
    }

    @Test
    fun amountsAtTheStartOfAStepSurvive() {
        val out = read("", "1.5 l Wasser kochen.", "2. Salzen.")
        assertEquals(listOf("1.5 l Wasser kochen.", "Salzen."), out.instructions.map { it.text })
    }
}
