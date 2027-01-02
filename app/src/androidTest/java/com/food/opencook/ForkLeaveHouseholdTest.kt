/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.food.opencook.data.ForkHouseholdCarry
import com.food.opencook.data.LocalDataWiper
import com.food.opencook.data.image.ImageStore
import com.food.opencook.data.local.OpenCookDatabase
import com.food.opencook.data.local.entity.ImageEntity
import com.food.opencook.data.local.entity.MessageEntity
import com.food.opencook.data.local.entity.PantryItemEntity
import com.food.opencook.data.local.entity.RecipeEntity
import com.food.opencook.data.settings.SettingsRepository
import com.food.opencook.sync.SyncClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ForkLeaveHouseholdTest {

    private val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    private lateinit var db: OpenCookDatabase
    private lateinit var settings: SettingsRepository
    private lateinit var wiper: LocalDataWiper
    private lateinit var carry: ForkHouseholdCarry
    private lateinit var store: File

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, OpenCookDatabase::class.java).build()
        store = File(context.cacheDir, "leave-${System.nanoTime()}.preferences_pb")
        settings = SettingsRepository(PreferenceDataStoreFactory.create { store })
        wiper = LocalDataWiper(db, ImageStore(context), settings)
        carry = ForkHouseholdCarry(db, settings, SyncClock(settings))
    }

    @After
    fun tearDown() {
        db.close()
        store.delete()
    }

    private fun message(stamp: String, dataset: String) =
        MessageEntity(stamp, dataset, "row", "name", "\"x\"", createdAt = 1)

    @Test
    fun leavingKeepsRecipesAndTheirPhotosOnly() = runBlocking {
        val dir = File(context.filesDir, "images").apply { mkdirs() }
        val kept = File(dir, "kept.jpg").apply { writeText("a") }
        val other = File(dir, "other.jpg").apply { writeText("b") }
        settings.setHousehold("code", "house-a", "A")
        db.recipeDao().upsertRecipeEntity(RecipeEntity(id = "r", name = "Test", createdAt = 1, updatedAt = 1))
        db.recipeDao().upsertImageRow(
            ImageEntity("i", "r", 0, remoteName = "kept.jpg", localPath = kept.absolutePath, isPrimary = true),
        )
        db.pantryDao().upsert(PantryItemEntity(id = "p", name = "Salt", createdAt = 1, updatedAt = 1))
        db.messageDao().insertAll(
            listOf(
                message("000000000000001-0000-n", "recipes"),
                message("000000000000002-0000-n", "pantry"),
            ),
        )

        wiper.wipeAndLeave()

        assertNull(settings.householdCodeOnce())
        assertTrue(db.recipeDao().recipeExists("r"))
        assertEquals(1, db.recipeDao().imagesForRecipe("r").size)
        assertTrue(kept.exists())
        assertFalse(other.exists())
        assertEquals(listOf("recipes"), db.messageDao().all().map { it.dataset })
        assertTrue(db.pantryDao().observeAll().first().isEmpty())

        // Back into the same household: stamps and upload state stay.
        carry.beforeJoining("house-a")
        assertEquals("000000000000001-0000-n", db.messageDao().all().single().timestamp)
        assertEquals("kept.jpg", db.recipeDao().imagesForRecipe("r").single().remoteName)
        assertNull(settings.leftHouseholdIdOnce())

        // Into another one: new stamps, and the photo is uploaded again.
        settings.setHousehold("code", "house-a", "A")
        wiper.wipeAndLeave()
        carry.beforeJoining("house-b")
        assertTrue(db.messageDao().all().single().timestamp > "000000000000001-0000-n")
        assertNull(db.recipeDao().imagesForRecipe("r").single().remoteName)
        kept.delete()
        Unit
    }
}
