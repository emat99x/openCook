/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.data.peer

import kotlinx.serialization.Serializable

/**
 * The app version that last changed how a recipe is built (fields and their meaning). Phones only
 * sync with each other when theirs match. Raise it together with every such change.
 */
const val RECIPE_FORMAT = "0.5.4-dev(4)"
const val RECIPE_FORMAT_HEADER = "X-Recipe-Format"

@Serializable
data class RecipeFormatDto(val version: String)
