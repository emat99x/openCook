/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.local.entity.MessageEntity
import com.food.opencook.data.restamp
import com.food.opencook.sync.Hlc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForkRestampTest {

    @Test
    fun newStampsAreUniqueAscendingAndKeepTheOrder() {
        val old = (0 until 70_000).map {
            MessageEntity("old$it", "recipes", "r$it", "name", "\"$it\"", createdAt = 1)
        }
        val start = Hlc(1_000, Hlc.MAX_COUNTER - 2, "node")
        val new = restamp(old, start)

        assertEquals(old.map { it.rowId }, new.map { it.rowId })
        val stamps = new.map { it.timestamp }
        assertEquals(stamps.sorted(), stamps)
        assertEquals(stamps.size, stamps.toSet().size)
        assertTrue(stamps.first() > start.pack())
        stamps.forEach { Hlc.parse(it) }
    }
}
