package com.food.opencook

import com.food.opencook.data.local.entity.ShoppingItemEntity
import com.food.opencook.data.recipeimport.IngredientLineParser
import com.food.opencook.data.recipeimport.MeinKochbuchImport
import com.food.opencook.util.Quantities
import com.food.opencook.util.Quantity
import com.food.opencook.util.ShoppingContribution
import com.food.opencook.util.ShoppingContributions
import org.junit.Assert.assertEquals
import org.junit.Test

/** openCook fork: amounts such as "4-6". */
class ForkRangeTest {
    @Test
    fun `an amount field holds a number or a range`() {
        assertEquals(Quantity(4.0, 6.0), Quantities.parse("4-6"))
        assertEquals(Quantity(1.5, 2.0), Quantities.parse("1,5 – 2"))
        assertEquals(Quantity(4.0, 6.0), Quantities.parse("6-4"))
        assertEquals(Quantity(4.0), Quantities.parse("4-4"))
        assertEquals(Quantity(null), Quantities.parse("etwas"))
        assertEquals("4-6", Quantities.format(4.0, 6.0))
    }

    @Test
    fun `imported lines keep both ends`() {
        val line = IngredientLineParser.parse("2-3 EL Öl")
        assertEquals(2.0, line.quantity)
        assertEquals(3.0, line.openCookQuantityMax)
        assertEquals("EL", line.unit)
        val other = MeinKochbuchImport.ingredient("1-2 EL", "Öl")
        assertEquals(1.0, other.quantity)
        assertEquals(2.0, other.openCookQuantityMax)
        assertEquals("EL", other.unit)
    }

    @Test
    fun `the shopping list adds up both ends`() {
        var shares = ShoppingContributions.plus(emptyList(), ShoppingContribution("a", null, 4.0, null, 6.0))
        shares = ShoppingContributions.plus(shares, ShoppingContribution("b", null, 2.0, null))
        val item = ShoppingContributions.apply(
            ShoppingItemEntity(id = "1", text = "Eier", createdAt = 0, updatedAt = 0), shares,
        )
        assertEquals("6-8", ShoppingContributions.amountText(item))
        assertEquals(6.0, item.quantity)
    }
}
