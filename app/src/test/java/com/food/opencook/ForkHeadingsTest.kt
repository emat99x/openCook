package com.food.opencook

import com.food.opencook.data.remote.dto.IngredientDto
import com.food.opencook.data.remote.dto.RecipeDto
import com.food.opencook.data.remote.mapper.ForkHeadings
import com.food.opencook.data.remote.mapper.toMappedRecipe
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Headings written the original's way ("For the dough:") become the fork's subheadings. */
class ForkHeadingsTest {

    @Test
    fun headingLinesOfTheOriginalBecomeSubheadings() {
        val mapped = RecipeDto(
            name = "Kuchen",
            openCookIngredients = listOf(
                IngredientDto(name = "Salz"),
                IngredientDto(name = "Für den Teig:"),
                IngredientDto(quantity = 200.0, unit = "g", name = "Mehl"),
                IngredientDto(name = "Belag:"),
                IngredientDto(quantity = 3.0, name = "Äpfel"),
            ),
        ).toMappedRecipe(sourcePhotoId = null, now = 0)
        assertEquals(listOf("Salz", "Mehl", "Äpfel"), mapped.ingredients.map { it.name })
        assertEquals(listOf(null, "Für den Teig", "Belag"), mapped.ingredients.map { it.section })
        assertEquals(listOf(0, 1, 2), mapped.ingredients.map { it.position })
    }

    @Test
    fun plainIngredientStringsAreReadToo() {
        val mapped = RecipeDto(name = "x", recipeIngredient = listOf("Teig:", "200 g Mehl"))
            .toMappedRecipe(sourcePhotoId = null, now = 0)
        assertEquals(listOf("200 g Mehl"), mapped.ingredients.map { it.name })
        assertEquals("Teig", mapped.ingredients.single().section)
    }

    @Test
    fun whatIsNotAHeadingStays() {
        assertNull(ForkHeadings.title(2.0, null, "Eier:"))
        assertNull(ForkHeadings.title(null, "g", "Mehl:"))
        assertNull(ForkHeadings.title(null, null, "2 EL Paste, selbstgemacht:"))
        assertNull(ForkHeadings.title(null, null, ":"))
        val mapped = RecipeDto(name = "x", recipeIngredient = listOf("Mehl", "Zum Servieren:"))
            .toMappedRecipe(sourcePhotoId = null, now = 0)
        assertEquals(listOf("Mehl", "Zum Servieren:"), mapped.ingredients.map { it.name })
    }
}
