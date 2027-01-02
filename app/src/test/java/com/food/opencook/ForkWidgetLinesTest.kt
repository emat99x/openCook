/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.local.entity.ShoppingItemEntity
import com.food.opencook.util.GroceryCategory
import com.food.opencook.widget.ForkShoppingLines
import com.food.opencook.widget.WidgetLine
import com.food.opencook.widget.WidgetSettings
import org.junit.Assert.assertEquals
import org.junit.Test

class ForkWidgetLinesTest {
    private fun item(id: String, text: String, manual: Boolean = false, checked: Boolean = false) =
        ShoppingItemEntity(id, text, checked = checked, manual = manual, createdAt = 0, updatedAt = 0)

    @Test
    fun pantryHidesRecipeLinesOnlyAndEveryAisleHasAHeading() {
        val lines = ForkShoppingLines.of(
            listOf(item("1", "Milch"), item("2", "Butter", manual = true), item("3", "Zwiebel", checked = true)),
            pantry = setOf("milch", "butter"),
            overrides = emptyMap(),
        )
        assertEquals(listOf("2", "3"), lines.filterIsInstance<WidgetLine.Item>().map { it.id }.sorted())
        assertEquals(2, lines.filterIsInstance<WidgetLine.Aisle>().size)
        assertEquals(true, lines.filterIsInstance<WidgetLine.Item>().first { it.id == "3" }.checked)
    }

    @Test
    fun aLearnedAisleWins() {
        val lines = ForkShoppingLines.of(listOf(item("1", "Zwiebel")), emptySet(), mapOf("zwiebel" to GroceryCategory.DAIRY))
        assertEquals(WidgetLine.Aisle(GroceryCategory.DAIRY), lines.first())
    }

    @Test
    fun transparencyBecomesOpacity() {
        assertEquals(255, WidgetSettings(transparency = 0).alpha)
        assertEquals(0, WidgetSettings(transparency = 100).alpha)
        assertEquals(127, WidgetSettings(transparency = 50).alpha)
    }
}
