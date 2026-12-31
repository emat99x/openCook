/*
 *  openCook
 *  Copyright (C) 2026 ematlabs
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

package com.food.opencook.data.remote.mapper

/**
 * Reads the ingredient headings of the original app (and of many recipe sites): a line of its own
 * with no amount that ends in a colon ("For the dough:"). The fork does not store headings that
 * way; the lines below get the heading as their subheading. Reading only — nothing is written
 * in this form.
 */
object ForkHeadings {

    /** The heading's title if this line is one, else null. */
    fun title(quantity: Double?, unit: String?, name: String): String? {
        val line = name.trim()
        if (quantity != null || !unit.isNullOrBlank() || !line.endsWith(':')) return null
        // Unstructured lines carry their amount in the text ("2 tbsp paste, homemade:").
        if (line.first().isDigit()) return null
        return line.trimEnd { it == ':' || it.isWhitespace() }.ifEmpty { null }
    }

    /**
     * For each line its heading title, or null for an ordinary line. A heading with nothing below
     * it stays an ordinary line, so that no text gets lost.
     */
    fun <T> titles(lines: List<T>, title: (T) -> String?): List<String?> {
        val found = lines.map(title)
        return found.mapIndexed { i, t -> t?.takeIf { i + 1 < found.size && found[i + 1] == null } }
    }
}
