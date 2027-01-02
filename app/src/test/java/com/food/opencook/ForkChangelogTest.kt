/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.update.ForkChangelog
import com.food.opencook.data.update.LogSection
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ForkChangelogTest {
    private val log = """
        # Changelog

        Intro.

        ## 1.0-dev(2) – 2027-01-03

        **Note** over
        two lines.

        ### Added
        - One thing that
          wraps.
        - `Two`.

        ## 1.0-dev(1) – 2027-01-02

        ### Fixed
        - Three.

        ## 1.0 – 2027-01-01
        - Four.
    """.trimIndent()

    @Test
    fun readsVersionsSectionsAndWrappedLines() {
        val releases = ForkChangelog.parse(log)
        assertEquals(listOf("1.0-dev(2)", "1.0-dev(1)", "1.0"), releases.map { it.version })
        assertEquals("Note over two lines.", releases[0].note)
        assertEquals(listOf(LogSection("Added", listOf("One thing that wraps.", "Two."))), releases[0].sections)
        assertEquals("2027-01-01", releases[2].date)
        assertEquals(listOf(LogSection(null, listOf("Four."))), releases[2].sections)
        assertNull(releases[1].note)
    }

    @Test
    fun translatedBlocksReplaceTheEnglishOnes() {
        val translated = ForkChangelog.translate(ForkChangelog.parse(log), "dev(2)\n• Eins\n• Zwei", "1.0")
        assertEquals(listOf(LogSection(null, listOf("Eins", "Zwei"))), translated[0].sections)
        assertEquals("Fixed", translated[1].sections.single().title)
        assertEquals(listOf("1.0-dev(2)", "1.0-dev(1)"), ForkChangelog.after(translated, "1.0").map { it.version })
    }

    @Test
    fun readsTheRealChangelog() {
        val file = listOf(File("../CHANGELOG.md"), File("CHANGELOG.md")).first { it.exists() }
        val releases = ForkChangelog.parse(file.readText())
        assertEquals(file.readLines().count { it.startsWith("## ") }, releases.size)
        assertTrue(releases.all { it.sections.isNotEmpty() || it.note != null })
    }
}
