package com.food.opencook

import com.food.opencook.data.local.entity.ShoppingItemEntity
import com.food.opencook.util.ShoppingContribution
import com.food.opencook.util.ShoppingContributions
import org.junit.Assert.assertEquals
import org.junit.Test

/** Two recipes wanting the same ingredient in different units: both amounts are shown. */
class ForkShoppingUnitsTest {
    @Test
    fun differentUnitsStandSideBySide() {
        val line = ShoppingItemEntity(id = "1", text = "Reis", position = 0, createdAt = 0, updatedAt = 0)
        val shares = ShoppingContributions.plus(
            listOf(ShoppingContribution("a", null, 1.0, "Tasse")),
            ShoppingContribution("b", null, 100.0, "g"),
        )
        assertEquals("1 Tasse + 100 g", ShoppingContributions.amountText(ShoppingContributions.apply(line, shares)))
    }
}
