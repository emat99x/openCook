/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.update.AppVersion
import com.food.opencook.data.update.ReleaseFeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ForkUpdateTest {

    private fun v(text: String) = AppVersion.parse(text)!!

    @Test
    fun versionsAreOrderedAsTheyWereBuilt() {
        val order = listOf("0.5", "0.5.1", "0.5.1-dev(14)", "0.5.2", "0.5.2-dev(1)", "0.5.2-dev(3)", "0.5.2-dev(10)", "0.5.3", "0.6")
        order.zipWithNext().forEach { (old, new) -> assertTrue("$old < $new", v(old) < v(new)) }
        assertNull(AppVersion.parse("nightly"))
    }

    private fun release(tag: String, pre: Boolean) =
        """{"tag_name":"$tag","prerelease":$pre,"draft":false,
            "assets":[{"name":"a.apk","size":5,"browser_download_url":"https://example.org/$tag.apk"}]}"""

    private val list = "[${release("0.5.2-dev(4)", true)},${release("0.5.2", false)},${release("0.5.1", false)}]"

    private fun offered(current: String, pre: Boolean) = ReleaseFeed.newer(list, current, pre)?.versionName

    @Test
    fun onlyNewerVersionsAreOffered() {
        assertEquals("0.5.2", offered("0.5.1", false))
        assertEquals("0.5.2-dev(4)", offered("0.5.2-dev(3)", true))
        assertNull(offered("0.5.2-dev(3)", false))
        assertNull(offered("0.5.2-dev(4)", true))
        assertNull(offered("0.5.3", true))
    }
}
