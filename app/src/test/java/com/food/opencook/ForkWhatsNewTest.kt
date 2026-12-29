/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.update.WhatsNew
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForkWhatsNewTest {
    @Test
    fun shownOnceAfterAnUpdateOnly() {
        assertFalse(WhatsNew.due(null, "1", updatedInstall = false))
        assertTrue(WhatsNew.due(null, "1", updatedInstall = true))
        assertTrue(WhatsNew.due("1", "2", updatedInstall = true))
        assertFalse(WhatsNew.due("2", "2", updatedInstall = true))
    }
}
