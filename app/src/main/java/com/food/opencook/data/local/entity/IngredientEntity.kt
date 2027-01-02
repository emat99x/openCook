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

package com.food.opencook.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One structured ingredient line: a numeric [quantity] + [unit] + [name]
 * (e.g. 400 / "g" / "Nudeln"). [quantity]/[unit] are null for non-quantifiable
 * items ("etwas Salz"). Structured (not free text) so the meal planner can scale
 * servings and the shopping list can sum same-unit amounts.
 */
@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("recipeId")],
)
data class IngredientEntity(
    @PrimaryKey val id: String,
    val recipeId: String,
    val position: Int,
    val quantity: Double?,
    val unit: String?,
    val name: String,
    /** Subheading this line is listed under ("Dough", "Topping"); null = none. */
    val section: String? = null,
    /** Id of the recipe this line stands for (a sauce that is its own recipe); null = a plain ingredient. */
    val linkedRecipeId: String? = null,
    /** Upper end of a range ("4-6": [quantity] 4, this 6); null = a single amount. */
    val quantityMax: Double? = null,
)

/** The subheading to print above line [i] of an ordered ingredient list, or null for none. */
fun List<IngredientEntity>.headingAt(i: Int): String? =
    this[i].section?.takeIf { it != getOrNull(i - 1)?.section }
