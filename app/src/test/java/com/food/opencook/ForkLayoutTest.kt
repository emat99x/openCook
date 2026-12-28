/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.export.IngredientColumns
import com.food.opencook.data.settings.FolderIconMap
import com.food.opencook.util.ServingsUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForkLayoutTest {

    @Test
    fun oneSectionKeepsOneColumn() {
        assertEquals(listOf(listOf(0)), IngredientColumns.split(listOf(100f)))
    }

    @Test
    fun twoSectionsStandSideBySideInRecipeOrder() {
        assertEquals(listOf(listOf(0), listOf(1)), IngredientColumns.split(listOf(40f, 90f)))
    }

    @Test
    fun theLongestOfThreeStandsAlone() {
        assertEquals(listOf(listOf(0), listOf(1, 2)), IngredientColumns.split(listOf(90f, 30f, 40f)))
        assertEquals(listOf(listOf(0, 2), listOf(1)), IngredientColumns.split(listOf(30f, 90f, 40f)))
        assertEquals(listOf(listOf(0, 1), listOf(2)), IngredientColumns.split(listOf(30f, 40f, 90f)))
    }

    @Test
    fun peopleAndPortionsReadTheSame() {
        val t = "%1\$s Portionen"
        assertEquals("4 Portionen", ServingsUnit.describe(4.0, null, "4 Personen", t))
        assertEquals("6 Portionen", ServingsUnit.describe(6.0, null, "für 4 Personen", t))
        assertEquals("4 Portionen", ServingsUnit.describe(4.0, "Personen", null, t))
        assertEquals("4-6 Portionen", ServingsUnit.describe(4.0, null, "4-6 Personen", t))
        assertEquals("4 Portionen", ServingsUnit.describe(null, null, "4", t))
        assertEquals("12 Stück", ServingsUnit.describe(12.0, "Stück", "4 Personen", t))
        assertEquals("1 Springform (26 cm)", ServingsUnit.describe(12.0, null, "1 Springform (26 cm)", t))
        assertNull(ServingsUnit.describe(null, null, " ", t))
    }

    @Test
    fun folderSymbolFollowsItsFolder() {
        val icons = mapOf("Brot" to "bread", "Kuchen" to "cake")
        assertEquals(mapOf("Gebäck" to "bread", "Kuchen" to "cake"), FolderIconMap.moved(icons, "Brot", "Gebäck"))
        assertEquals(mapOf("Kuchen" to "cake"), FolderIconMap.moved(icons, "Brot", "Kuchen"))
        assertEquals(icons, FolderIconMap.moved(icons, "Brot", "Brot"))
        assertEquals(icons, FolderIconMap.decode(FolderIconMap.encode(icons)))
        assertEquals(emptyMap<String, String>(), FolderIconMap.decode("not json"))
    }
}
