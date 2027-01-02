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

package com.food.opencook.data

import com.food.opencook.data.image.ImageStore
import com.food.opencook.data.local.OpenCookDatabase
import com.food.opencook.data.settings.SettingsRepository
import com.food.opencook.sync.SyncDatasets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Removes the current household from this device when leaving it.
 *
 * openCook fork: the recipes stay, with their photos, likes and their part of the message log.
 *
 * Wipes:
 *  - shopping list, pantry, meal plans, learned corrections, jobs, product cache and their
 *    part of the message log
 *  - image files no kept recipe uses
 *  - the household credential in DataStore (flips the app back to onboarding)
 *
 * Keeps:
 *  - the device's stable sync node id and HLC (reusable in any future household)
 *  - app preferences (theme, dynamic color, etc.)
 */
@Singleton
class LocalDataWiper @Inject constructor(
    private val database: OpenCookDatabase,
    private val imageStore: ImageStore,
    private val settings: SettingsRepository,
) {
    /** Not cancellable: the settings page that starts this closes while it runs. */
    suspend fun wipeAndLeave() = withContext(NonCancellable + Dispatchers.IO) {
        // First, so no new sync round runs against a half-emptied log.
        settings.clearHousehold()
        val dao = database.forkHouseholdDao()
        dao.keepOnlyRecipes(RECIPE_DATASETS)
        imageStore.wipeExcept(dao.imagePaths().toSet())
    }

    private companion object {
        val RECIPE_DATASETS = listOf(
            SyncDatasets.RECIPES,
            SyncDatasets.INGREDIENTS,
            SyncDatasets.INSTRUCTIONS,
            SyncDatasets.NUTRITION,
            SyncDatasets.RECIPE_LIKES,
        )
    }
}
