/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.recipeimport

import java.util.Base64

/**
 * The readable Markdown export cannot be parsed back reliably (localized labels, rounded
 * layout), so it additionally carries the recipe's JSON in an HTML comment, which Markdown
 * viewers do not show. Importing reads that block; hand edits to the visible text are ignored.
 */
object MarkdownRecipeData {

    private val BLOCK = Regex("""<!-- opencook-recipe:v1 ([A-Za-z0-9+/=]+) -->""")

    fun append(markdown: String, recipeJson: String): String =
        markdown + "\n<!-- opencook-recipe:v1 " +
            Base64.getEncoder().encodeToString(recipeJson.encodeToByteArray()) + " -->\n"

    /** The embedded recipes as a JSON array, or null if [text] has no data block. */
    fun extract(text: String): String? {
        val recipes = BLOCK.findAll(text)
            .mapNotNull { runCatching { Base64.getDecoder().decode(it.groupValues[1]).decodeToString() }.getOrNull() }
            .toList()
        return if (recipes.isEmpty()) null else recipes.joinToString(",", "[", "]")
    }
}
