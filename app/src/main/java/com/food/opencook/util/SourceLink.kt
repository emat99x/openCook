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
package com.food.opencook.util

import java.net.URI

/** A recipe's source (RecipeEntity.sourceUrl): free text or a web address, and which of those to link. */
object SourceLink {

    /** An http(s) address with a host — the only kind worth offering as a link. */
    fun isWebUrl(url: String?): Boolean = host(url) != null

    /** "chefkoch.de" for "https://www.chefkoch.de/rezepte/…" — the short form shown as the link. */
    fun host(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val uri = runCatching { URI(url.trim()) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase() !in setOf("http", "https")) return null
        return uri.host?.lowercase()?.removePrefix("www.")?.takeIf { it.isNotBlank() }
    }

    /**
     * The source as typed in the editor, ready to store: blank → null, a bare "chefkoch.de/…"
     * gets "https://" so it opens like any imported link, anything else ("Grandma") stays as typed.
     */
    fun normalize(input: String?): String? {
        val trimmed = input?.trim().takeUnless { it.isNullOrEmpty() } ?: return null
        if ("://" in trimmed || trimmed.any(Char::isWhitespace) || trimmed.startsWith("@")) return trimmed
        val domain = host("https://$trimmed")?.let { DOMAIN.containsMatchIn(it) } == true
        return if (domain) "https://$trimmed" else trimmed
    }

    /** openCook fork: the source is free text, so the editor accepts anything. */
    fun isValidInput(@Suppress("UNUSED_PARAMETER") input: String?): Boolean = true

    private val DOMAIN = Regex("""\.\p{L}{2,}$""")
}
