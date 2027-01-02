package com.food.opencook

import com.food.opencook.data.recipeimport.RecipeBundle
import com.food.opencook.data.recipeimport.newerThanApp
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForkFileVersionTest {
    @Test
    fun `only a newer file is reported`() {
        assertEquals("0.5.5", newerThanApp("0.5.5", "0.5.4-dev(4)"))
        assertEquals("0.5.4-dev(5)", newerThanApp("0.5.4-dev(5)", "0.5.4-dev(4)"))
        assertNull(newerThanApp("0.5.4-dev(4)", "0.5.4-dev(4)"))
        assertNull(newerThanApp("0.5.3", "0.5.4"))
        assertNull(newerThanApp(null, "0.5.4"))
        assertNull(newerThanApp("abc", "0.5.4"))
    }

    @Test
    fun `a single file carries its version`() {
        val file = """{"@type":"Recipe","name":"Test","openCookAppVersion":"9.0","recipeIngredient":["1 Ei"]}"""
        assertEquals("9.0", RecipeBundle.read(file.toByteArray(), Json).single().appVersion)
    }
}
