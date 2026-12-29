/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

/**
 * A version of this fork: "<release>" or "<release>-dev(<n>)". The pre-releases of a release
 * are built after it, so they are newer than it and older than the next release:
 * 0.5.2 < 0.5.2-dev(1) < 0.5.2-dev(2) < 0.5.3.
 */
data class AppVersion(val release: List<Int>, val dev: Int) : Comparable<AppVersion> {

    override fun compareTo(other: AppVersion): Int {
        for (i in 0 until maxOf(release.size, other.release.size)) {
            val c = release.getOrElse(i) { 0 }.compareTo(other.release.getOrElse(i) { 0 })
            if (c != 0) return c
        }
        return dev.compareTo(other.dev)
    }

    companion object {
        private val PATTERN = Regex("""^(\d+(?:\.\d+)*)(?:-dev\((\d+)\))?$""")

        fun parse(text: String): AppVersion? {
            val match = PATTERN.matchEntire(text.trim()) ?: return null
            val release = match.groupValues[1].split('.').map { it.toIntOrNull() ?: return null }
            return AppVersion(release, match.groupValues[2].toIntOrNull() ?: 0)
        }
    }
}
