/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.recipeimport

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/** An open question: which of these recipes? Null as the answer means none at all. */
class ChoiceRequest(
    val names: List<String?>,
    val answer: CompletableDeferred<Set<Int>?>,
    /** openCook fork: set if the file comes from a newer app version than this one. */
    val newerVersion: String? = null,
)

/** Lets a running import ask the screen which recipes of a file to take. */
@Singleton
class RecipeChoice @Inject constructor() {
    private val _request = MutableStateFlow<ChoiceRequest?>(null)
    val request = _request.asStateFlow()

    private val oneAtATime = Mutex()

    /** Asks if there are several recipes or [always]; returns those to import, null if cancelled. */
    suspend fun choose(recipes: List<ImportedRecipe>, always: Boolean): List<ImportedRecipe>? {
        // A file from a newer version is always asked about, so the warning is seen.
        val newer = recipes.firstNotNullOfOrNull { newerThanApp(it.appVersion) }
        if (recipes.size < 2 && !always && newer == null) return recipes
        return oneAtATime.withLock {
            val request = ChoiceRequest(recipes.map { it.dto.name }, CompletableDeferred(), newer)
            _request.value = request
            try {
                request.answer.await()?.let { picked -> recipes.filterIndexed { index, _ -> index in picked } }
            } finally {
                _request.compareAndSet(request, null)
            }
        }
    }
}
