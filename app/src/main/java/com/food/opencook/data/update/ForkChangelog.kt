/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

/** One version of the update log. */
data class LogRelease(
    val version: String,
    val date: String?,
    val note: String?,
    val sections: List<LogSection>,
) {
    val preRelease: Boolean get() = "-dev" in version
}

/** "Added", "Changed", "Fixed", …; a null [title] is a plain list without a heading. */
data class LogSection(val title: String?, val items: List<String>)

/** Reads the fork's part of the update log out of CHANGELOG.md, which the app carries along. */
object ForkChangelog {
    const val ASSET = "CHANGELOG.md"
    private val RELEASE = Regex("""^##\s+(\S+)(?:\s+[–-]\s+(\d{4}-\d{2}-\d{2}))?\s*$""")

    fun parse(markdown: String): List<LogRelease> {
        val releases = mutableListOf<LogRelease>()
        var version: String? = null
        var date: String? = null
        var note = StringBuilder()
        var sections = mutableListOf<Pair<String?, MutableList<String>>>()

        fun close() {
            val name = version ?: return
            releases += LogRelease(
                name, date, plain(note.toString()).ifEmpty { null },
                sections.filter { it.second.isNotEmpty() }.map { s -> LogSection(s.first, s.second.map(::plain)) },
            )
        }

        for (line in markdown.lines()) {
            val release = RELEASE.matchEntire(line)
            val text = line.trim()
            when {
                release != null && AppVersion.parse(release.groupValues[1]) != null -> {
                    close()
                    version = release.groupValues[1]
                    date = release.groupValues[2].ifEmpty { null }
                    note = StringBuilder()
                    sections = mutableListOf()
                }
                version == null || text.isEmpty() -> Unit
                text.startsWith("### ") -> sections.add(text.removePrefix("### ") to mutableListOf())
                text.startsWith("- ") -> {
                    if (sections.isEmpty()) sections.add(null to mutableListOf())
                    sections.last().second.add(text.removePrefix("- "))
                }
                // A wrapped line belongs to the entry above it, or to the text under the version.
                line.startsWith(" ") && sections.lastOrNull()?.second?.isNotEmpty() == true -> {
                    val items = sections.last().second
                    items[items.lastIndex] = items.last() + " " + text
                }
                sections.isEmpty() -> note.append(text).append(' ')
            }
        }
        close()
        return releases
    }

    /**
     * The translated short list of the "what's new" text ("dev(3)" followed by "•" lines) laid
     * over the log: those versions read in the app language, older ones stay as written.
     */
    fun translate(releases: List<LogRelease>, whatsNew: String, since: String): List<LogRelease> {
        val blocks = mutableMapOf<String, MutableList<String>>()
        var current: MutableList<String>? = null
        for (line in whatsNew.lines().map { it.trim() }.filter { it.isNotEmpty() }) {
            if (line.startsWith("•")) current?.add(line.removePrefix("•").trim())
            else current = blocks.getOrPut("$since-$line") { mutableListOf() }
        }
        return releases.map { release ->
            val items = blocks[release.version]
            if (items.isNullOrEmpty()) release
            else release.copy(note = null, sections = listOf(LogSection(null, items)))
        }
    }

    /** The versions that came after [since]. */
    fun after(releases: List<LogRelease>, since: String): List<LogRelease> {
        val base = AppVersion.parse(since) ?: return releases
        return releases.filter { release -> AppVersion.parse(release.version)?.let { it > base } == true }
    }

    private fun plain(text: String): String =
        text.replace("**", "").replace("`", "").replace(Regex("""\[([^]]+)]\([^)]*\)"""), "$1").trim()
}
