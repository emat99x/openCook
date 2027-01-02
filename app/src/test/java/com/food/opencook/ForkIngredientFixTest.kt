package com.food.opencook

import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.util.IngredientFix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForkIngredientFixTest {
    private fun line(quantity: Double?, unit: String?, name: String) =
        IngredientEntity("i", "r", 0, quantity, unit, name)

    private fun fix(quantity: Double?, unit: String?, name: String) =
        IngredientFix.propose(line(quantity, unit, name))
            ?.let { listOf(it.quantity, it.quantityMax, it.unit, it.name) }

    @Test
    fun `amounts and units leave the name`() {
        assertEquals(listOf(4.0, 6.0, null, "Eier"), fix(null, null, "4-6 Eier"))
        assertEquals(listOf(2.0, null, "EL", "Öl"), fix(null, null, "2 EL Öl"))
        assertEquals(listOf(500.0, null, "g", "Mehl"), fix(null, null, "500g Mehl"))
        assertEquals(listOf(null, null, "Prise", "Salz"), fix(null, null, "Prise Salz"))
        assertEquals(listOf(3.0, null, "EL", "Öl"), fix(3.0, null, "EL Öl"))
        assertEquals(listOf(2.0, null, "Stück", "Zwiebel"), fix(2.0, "", "Stück Zwiebel"))
        assertEquals(listOf(4.0, 6.0, null, "Eier"), fix(4.0, null, "-6 Eier"))
        assertEquals(listOf(4.0, 6.0, "EL", "Öl"), fix(4.0, null, "bis 6 EL Öl"))
        assertEquals(listOf(4.0, 6.0, null, "Eier"), fix(4.0, "-6", "Eier"))
    }

    @Test
    fun `names and correct lines stay`() {
        assertNull(fix(null, null, "Salz"))
        assertNull(fix(null, null, "7-Kräuter-Mischung"))
        assertNull(fix(null, null, "3er Pack Hefe"))
        assertNull(fix(null, null, "4 EL"))
        assertNull(fix(null, "Dose", "400 g Tomaten"))
        assertNull(fix(200.0, "g", "Mehl"))
        assertNull(fix(2.0, null, "Eier"))
        assertNull(IngredientFix.propose(line(null, null, "2 EL Sauce").copy(linkedRecipeId = "x")))
    }
}
