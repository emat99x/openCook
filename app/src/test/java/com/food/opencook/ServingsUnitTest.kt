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

import com.food.opencook.util.ServingsUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ServingsUnitTest {

    @Test
    fun onlyAnOwnWordIsStored() {
        assertEquals("Stück", ServingsUnit.toStored("  Stück ", "Portionen"))
        assertNull(ServingsUnit.toStored(null, "Portionen"))
        assertNull(ServingsUnit.toStored("  ", "Portionen"))
        assertNull(ServingsUnit.toStored("portionen", "Portionen"))
    }

    @Test
    fun takesTheWordFromASimpleImportedYield() {
        assertEquals("Stück", ServingsUnit.fromYield("12 Stück", 12))
        assertNull(ServingsUnit.fromYield("4-6 Portionen", 4))
        assertNull(ServingsUnit.fromYield("1 Springform (26 cm)", 1))
        assertNull(ServingsUnit.fromYield("12 Stück", 4))
        assertNull(ServingsUnit.fromYield(null, 4))
    }

    @Test
    fun formatsWithTheOwnWordOrTheDefault() {
        assertEquals("12 Stück", ServingsUnit.format("12", "Stück", "%1\$s Portionen"))
        assertEquals("4 Portionen", ServingsUnit.format("4", null, "%1\$s Portionen"))
    }
}
