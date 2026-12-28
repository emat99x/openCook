/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.settings

import kotlinx.serialization.builtins.MapSerializer
import kotlinx.serialization.builtins.serializer
import kotlinx.serialization.json.Json

/** The stored form of the folder symbols, free of Android so that it can be tested. */
object FolderIconMap {

    private val serializer = MapSerializer(String.serializer(), String.serializer())

    fun encode(icons: Map<String, String>): String = Json.encodeToString(serializer, icons)

    /** Empty for nothing stored or text that cannot be read. */
    fun decode(text: String?): Map<String, String> =
        text?.let { runCatching { Json.decodeFromString(serializer, it) }.getOrNull() }.orEmpty()

    /**
     * After folder [from] was renamed to [to]: its symbol goes along. When merged into a
     * folder that has its own symbol, that one stays.
     */
    fun moved(icons: Map<String, String>, from: String, to: String): Map<String, String> {
        if (from == to) return icons
        val symbol = icons[from] ?: return icons
        val rest = icons - from
        return if (to in rest) rest else rest + (to to symbol)
    }
}
