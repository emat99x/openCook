/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.util.Numbers
import com.food.opencook.util.Portions
import com.food.opencook.util.Quantities
import com.food.opencook.util.Quantity
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class ForkDecimalTest {
    private val before = Locale.getDefault()

    @After
    fun restore() = Locale.setDefault(before)

    @Test
    fun amountsAndPortionsShareTheSeparatorOfTheLanguage() {
        Locale.setDefault(Locale.GERMANY)
        assertEquals("1,5", Numbers.formatQuantity(1.5))
        assertEquals("1,5", Portions.format(1.5))
        assertEquals("1000", Numbers.formatQuantity(1000.0))
        assertEquals("0,125", Numbers.formatQuantity(0.125))
        assertEquals("1,5-2 l Milch", Numbers.displayIngredient(1.5, "l", "Milch", 2.0))
        Locale.setDefault(Locale.US)
        assertEquals("1.5", Numbers.formatQuantity(1.5))
        assertEquals("1.5", Portions.format(1.5))
    }

    @Test
    fun whatIsShownCanBeReadBack() {
        for (tag in listOf("de-DE", "en-US", "fr-FR", "es-ES", "ar-EG")) {
            Locale.setDefault(Locale.forLanguageTag(tag))
            val shown = Quantities.format(1.5, 2.25)!!
            assertEquals(tag, Quantity(1.5, 2.25), Quantities.parse(shown))
        }
    }
}
