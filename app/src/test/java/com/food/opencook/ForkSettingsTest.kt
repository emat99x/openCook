/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import com.food.opencook.data.settings.SettingsRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ForkSettingsTest {

    @get:Rule
    val folder = TemporaryFolder()

    @Test
    fun collectionFoldersStayOnAfterTheKeyWasRenamed() = runBlocking {
        val store = PreferenceDataStoreFactory.create { File(folder.root, "t.preferences_pb") }
        val settings = SettingsRepository(store)
        assertEquals(false, settings.collectionFolders.first())

        store.edit { it[booleanPreferencesKey("experimental_collection_folders")] = true }
        assertEquals(true, settings.collectionFolders.first())

        settings.setCollectionFolders(false)
        assertEquals(false, settings.collectionFolders.first())
    }
}
