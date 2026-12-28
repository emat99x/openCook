/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.backup.BackupReader
import com.food.opencook.data.export.RecipeArchive
import com.food.opencook.data.backup.RecipeDtoEncoder
import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.data.local.entity.InstructionEntity
import com.food.opencook.data.local.entity.RecipeEntity
import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.data.recipeimport.MarkdownRecipeData
import com.food.opencook.data.recipeimport.RecipeBundle
import com.food.opencook.data.remote.dto.RecipeDto
import com.food.opencook.data.remote.mapper.MappedRecipe
import com.food.opencook.data.remote.mapper.toMappedRecipe
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayOutputStream

/** Every field the fork added has to survive each way a recipe can leave and re-enter the app. */
class ForkBackupTest {

    private val json = Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }

    private val full = RecipeWithDetails(
        recipe = RecipeEntity(
            id = "r1", name = "Kuchen", description = null, recipeYield = null, servings = 3,
            servingsUnit = "Stück", servingsExact = 2.5, ovenTemperature = 180, ovenMode = "top_bottom",
            category = null, notes = null, tags = null, prepTime = "PT1H15M", cookTime = "PT40M",
            totalTime = null, sourcePhotoId = null, householdId = null, createdAt = 1, updatedAt = 2,
        ),
        ingredients = listOf(
            IngredientEntity("i1", "r1", 0, 2.5, "g", "Mehl", section = "Teig"),
            IngredientEntity("i2", "r1", 1, null, null, "Zucker", section = "Guss"),
        ),
        instructions = listOf(InstructionEntity("s1", "r1", 0, "Backen.")),
        images = emptyList(),
        nutrition = null,
    )

    /** Only a name and an oven setting, nothing else yet. */
    private val bare = full.copy(
        recipe = full.recipe.copy(id = "r2", name = "Entwurf"),
        ingredients = emptyList(),
        instructions = emptyList(),
    )

    private fun map(dto: RecipeDto): MappedRecipe = dto.copy(image = emptyList()).toMappedRecipe(null, now = 0)

    private fun assertSame(expected: RecipeWithDetails, actual: MappedRecipe) {
        val e = expected.recipe
        val a = actual.recipe
        assertEquals(e.id, a.id)
        assertEquals(e.name, a.name)
        assertEquals(e.servings, a.servings)
        assertEquals(e.servingsUnit, a.servingsUnit)
        assertEquals(e.servingsExact, a.servingsExact)
        assertEquals(e.ovenTemperature, a.ovenTemperature)
        assertEquals(e.ovenMode, a.ovenMode)
        assertEquals(e.prepTime, a.prepTime)
        assertEquals(e.cookTime, a.cookTime)
        assertEquals(expected.ingredients.map { it.section }, actual.ingredients.map { it.section })
        assertEquals(expected.ingredients.map { it.quantity }, actual.ingredients.map { it.quantity })
    }

    @Test
    fun archiveOfSelectedRecipesIsAValidBackupAndImportable() {
        val out = ByteArrayOutputStream()
        RecipeArchive.write(out, listOf(full, bare), json, "test", null)
        val bytes = out.toByteArray()

        assertEquals(2, BackupReader(json).readManifest(bytes.inputStream()).counts.recipes)
        val read = RecipeBundle.read(bytes, json)
        assertEquals(2, read.size)
        assertSame(full, map(read[0].dto))
        assertSame(bare, map(read[1].dto))
    }

    @Test
    fun markdownCarriesTheWholeRecipe() {
        val data = json.encodeToString(RecipeDto.serializer(), RecipeDtoEncoder.encode(full, null))
        val file = MarkdownRecipeData.append("# Kuchen\n\n## Zutaten\n\n- Mehl\n", data)

        val read = RecipeBundle.read(file.encodeToByteArray(), json)
        assertEquals(1, read.size)
        assertSame(full, map(read[0].dto))
    }

    @Test
    fun markdownWithoutDataBlockIsNotGuessed() {
        assertNull(MarkdownRecipeData.extract("# Kuchen\n\n- Mehl\n"))
    }
}
