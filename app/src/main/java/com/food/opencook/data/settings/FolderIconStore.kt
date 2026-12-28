/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Which symbol each collection folder carries (collection name → symbol key). Kept on this
 * device; a full backup takes it along.
 */
@Singleton
class FolderIconStore @Inject constructor(private val dataStore: DataStore<Preferences>) {

    private val key = stringPreferencesKey("fork_folder_icons")

    val icons: Flow<Map<String, String>> =
        dataStore.data.map { FolderIconMap.decode(it[key]) }.distinctUntilChanged()

    suspend fun all(): Map<String, String> = icons.first()

    suspend fun set(folder: String, icon: String?) = change {
        if (icon == null) it - folder else it + (folder to icon)
    }

    suspend fun move(from: String, to: String) = change { FolderIconMap.moved(it, from, to) }

    suspend fun remove(folders: Set<String>) = change { it - folders }

    /** For a restore: what was chosen on this device stays. */
    suspend fun addMissing(restored: Map<String, String>) = change { restored + it }

    private suspend fun change(transform: (Map<String, String>) -> Map<String, String>) {
        dataStore.edit { it[key] = FolderIconMap.encode(transform(FolderIconMap.decode(it[key]))) }
    }
}
