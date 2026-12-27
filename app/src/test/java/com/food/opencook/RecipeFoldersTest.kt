/*
 *  openCook
 *  Copyright (C) 2026 olie.xdev <olie.xdeveloper@googlemail.com>
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.food.opencook

import com.food.opencook.ui.recipes.RecipeFolders
import org.junit.Assert.assertEquals
import org.junit.Test

class RecipeFoldersTest {

    @Test
    fun blankCollectionsShareTheNoCollectionFolder() {
        assertEquals(RecipeFolders.NONE, RecipeFolders.keyOf(null))
        assertEquals(RecipeFolders.NONE, RecipeFolders.keyOf("  "))
        assertEquals("Baking", RecipeFolders.keyOf("Baking"))
    }

    @Test
    fun foldersAreSortedByNameWithNoCollectionLast() {
        val items = listOf("a" to null, "b" to "Soups", "c" to "Baking", "d" to "Soups")
        val folders = RecipeFolders.group(items) { it.second }
        assertEquals(listOf("Baking", "Soups", RecipeFolders.NONE), folders.map { it.first })
        assertEquals(listOf("b", "d"), folders[1].second.map { it.first })
    }
}
