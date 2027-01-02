/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.recipeimport.MeinKochbuchImport
import com.food.opencook.data.recipeimport.RecipeBundle
import com.food.opencook.data.remote.mapper.toMappedRecipe
import com.food.opencook.util.portions
import kotlinx.serialization.json.Json
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.zip.GZIPOutputStream

class MeinKochbuchImportTest {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }

    private fun gzip(text: String): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPOutputStream(out).use { it.write(text.encodeToByteArray()) }
        return out.toByteArray()
    }

    private val photo = byteArrayOf(1, 2, 3)

    private val recipe = """
        {"id":"a","nm":"Probe","prs":1.5,"prsTp":"Stück","fol":"f2","folders":["f1","f2"],
         "img":"${Base64.getEncoder().encodeToString(photo)}","src":"Oma","time":90,
         "ing":[{"qnt":"|%group%|","nm":"Teig"},{"qnt":"500 g ","nm":"Mehl"},{"qnt":"","nm":"Salz"}],
         "stps":[{"txt":"Kneten. Ruhen lassen.","img":null}]}
    """

    @Test
    fun backupIsTranslated() {
        val file = gzip("""{"recipes":{"a":$recipe},"folders":{"f1":{"nm":"Extra"},"f2":{"nm":"Dessert"}}}""")
        val read = RecipeBundle.read(file, json).single()
        assertArrayEquals(photo, read.imageBytes)
        val out = read.dto.toMappedRecipe(sourcePhotoId = null, now = 0)
        assertNull("several folders: no collection", out.recipe.cookbook)
        assertEquals("Extra", out.recipe.tags)
        assertEquals("dessert", out.recipe.category)
        assertEquals("Stück", out.recipe.servingsUnit)
        assertEquals(1.5, out.recipe.portions)
        assertEquals("Oma", out.recipe.sourceUrl)
        assertEquals("PT90M", out.recipe.cookTime)
        assertNull(out.recipe.prepTime)
        assertNull(out.recipe.totalTime)
        assertEquals(listOf("Teig", "Teig"), out.ingredients.map { it.section })
        assertEquals(listOf(500.0, null), out.ingredients.map { it.quantity })
        assertEquals(listOf("Kneten. Ruhen lassen."), out.instructions.map { it.text })
    }

    @Test
    fun aSingleFolderBecomesTheCollectionEvenIfTheOldFieldSaysOtherwise() {
        val one = recipe.replace("\"folders\":[\"f1\",\"f2\"]", "\"folders\":[\"f1\"]")
        val file = gzip("""{"recipes":{"a":$one},"folders":{"f1":{"nm":"Extra"},"f2":{"nm":"Dessert"}}}""")
        val out = RecipeBundle.read(file, json).single().dto.toMappedRecipe(sourcePhotoId = null, now = 0)
        assertEquals("Extra", out.recipe.cookbook)
        assertNull(out.recipe.tags)
        assertNull(out.recipe.category)
    }

    @Test
    fun portionUnitsAreKept() {
        fun unit(stored: String) = RecipeBundle.read(gzip(recipe.replace("\"Stück\"", "\"$stored\"")), json)
            .single().dto.toMappedRecipe(sourcePhotoId = null, now = 0).recipe.servingsUnit
        // The default word stays unset, so openCook shows it in the device's language.
        assertNull(unit("Portionen"))
        assertNull(unit("Portion"))
        listOf("Stück", "Stk.", "Backbleche", "Muffins").forEach { assertEquals(it, unit(it)) }
    }

    @Test
    fun singleRecipeFileHasNoFolderNames() {
        val read = RecipeBundle.read(gzip(recipe), json).single()
        assertNull(read.dto.cookbook)
        assertEquals("Probe", read.dto.name)
    }

    @Test
    fun amountsAreSplitWhereThatIsSafe() {
        fun split(amount: String) = MeinKochbuchImport.ingredient(amount, "X").let { Triple(it.quantity, it.unit, it.name) }
        assertEquals(Triple(0.25, "l", "X"), split("1/4 l"))
        assertEquals(Triple(0.5, "TL", "X"), split("½ TL"))
        assertEquals(Triple(1.5, "kg", "X"), split("1,5kg"))
        assertEquals(Triple(1.5, null, "X"), split("1 1/2"))
        // A range keeps its lower end here and the upper one beside it (ForkRangeTest).
        assertEquals(Triple(1.0, "EL", "X"), split("1-2 EL"))
        assertEquals(Triple(80.0, "g", "X"), split("80 -100 g"))
        assertEquals(Triple(null, null, "X (etwas)"), split("etwas"))
    }
}
