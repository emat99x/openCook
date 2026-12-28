/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.export

/**
 * Spreads the ingredient sections (one per subheading) of the print layout over two columns
 * of similar height: with three sections the longest stands alone and the two shorter ones
 * are stacked beside it.
 */
object IngredientColumns {

    /**
     * [heights] of the sections in recipe order → the section indices of each column, in
     * recipe order; the column with the first section comes first. One section, one column.
     */
    fun split(heights: List<Float>): List<List<Int>> {
        if (heights.size < 2) return listOf(heights.indices.toList())
        val columns = List(2) { mutableListOf<Int>() }
        val filled = FloatArray(2)
        // Tallest first, each into the lower column.
        heights.indices.sortedByDescending { heights[it] }.forEach { i ->
            val target = if (filled[1] < filled[0]) 1 else 0
            columns[target] += i
            filled[target] += heights[i]
        }
        return columns.map { it.sorted() }.sortedBy { it.first() }
    }
}
