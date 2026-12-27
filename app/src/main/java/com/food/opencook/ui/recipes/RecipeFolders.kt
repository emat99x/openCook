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

package com.food.opencook.ui.recipes

import java.text.Collator

/** The recipe list grouped into one folder per cookbook/collection. */
internal object RecipeFolders {

    /** Folder key of the recipes that belong to no collection. */
    const val NONE = ""

    fun keyOf(cookbook: String?): String = cookbook?.takeIf { it.isNotBlank() } ?: NONE

    /**
     * The folder that renaming [key] to [newName] would merge it into: another one with that
     * name, ignoring case and surrounding blanks. Null if the name is still free.
     */
    fun mergeTarget(keys: Set<String>, key: String, newName: String): String? =
        keys.firstOrNull { it != key && it != NONE && it.trim().equals(newName.trim(), ignoreCase = true) }

    /**
     * [items] as (folder key, content) pairs: folders by name, locale-aware, the one for
     * recipes without a collection last. The order inside a folder is the order of [items].
     */
    fun <T> group(items: List<T>, cookbookOf: (T) -> String?): List<Pair<String, List<T>>> {
        val collator = Collator.getInstance().apply { strength = Collator.SECONDARY }
        return items.groupBy { keyOf(cookbookOf(it)) }
            .toList()
            .sortedWith(
                compareBy<Pair<String, List<T>>> { it.first == NONE }
                    .thenComparing({ it.first }, collator),
            )
    }
}
