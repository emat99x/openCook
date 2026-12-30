package com.food.opencook

import com.food.opencook.data.recipeimport.RecipeImportParser
import com.food.opencook.data.recipeimport.WebRecipeFields
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForkWebImportTest {
    private val json = Json { ignoreUnknownKeys = true }
    private fun parse(extra: String, step: String = "Alles verrühren.") = RecipeImportParser.parse(
        """{"@type":"Recipe","name":"Test","recipeInstructions":["$step"]$extra}""", json,
    ).single()

    @Test fun listYieldAndBrokenDuration() {
        val dto = parse(""","recipeYield":["8","8 Portionen"],"cookTime":"PTM"""")
        assertEquals(8, dto.openCookServings)
        assertNull(dto.cookTime)
    }

    @Test fun unknownFieldsAreIgnoredAndMissingOnesStayEmpty() {
        val dto = parse(""","openCookSomethingFromTheFuture":{"a":1}""")
        assertNull(dto.cookTime)
        assertNull(dto.openCookServings)
        assertNull(dto.openCookOvenTemperature)
        assertNull(dto.openCookOvenMode)
    }

    @Test fun ovenFromSteps() {
        val dto = WebRecipeFields.fill(parse("", "Das Backrohr auf 200 °C Ober-/Unterhitze vorheizen."))
        assertEquals(200, dto.openCookOvenTemperature)
        assertEquals("top_bottom", dto.openCookOvenMode)
        val fan = WebRecipeFields.fill(parse("", "Den Backofen auf 180 Grad Heißluft vorheizen."))
        assertEquals("convection", fan.openCookOvenMode)
    }

    @Test fun abbreviationsDoNotSplitTheSentence() {
        val dto = WebRecipeFields.fill(parse("", "Bei 170 Grad ca. 30 Minuten backen."))
        assertEquals(170, dto.openCookOvenTemperature)
    }

    @Test fun otherTemperaturesAreNotTheOven() {
        for (step in listOf("Die Schokolade auf unter 35 °C abkühlen.", "Bis zur Kerntemperatur von 90 °C backen.")) {
            assertNull(WebRecipeFields.fill(parse("", step)).openCookOvenTemperature)
        }
    }
}
