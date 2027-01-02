/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.data.local.entity.RecipeEntity
import com.food.opencook.di.DatabaseModule
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** openCook fork: a database of 0.5.4-dev(3) (version 12) opens with its recipes. */
@RunWith(AndroidJUnit4::class)
class ForkMigrationTest {
    @Test
    fun version12IsTakenOver() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        context.deleteDatabase("opencook.db")
        DatabaseModule.provideDatabase(context).apply {
            recipeDao().upsertRecipe(
                RecipeEntity(id = "r", name = "Test", createdAt = 1, updatedAt = 1),
                listOf(IngredientEntity("i", "r", 0, 4.0, "g", "Flour")),
                emptyList(),
                null,
            )
            close()
        }
        SQLiteDatabase.openDatabase(
            context.getDatabasePath("opencook.db").path, null, SQLiteDatabase.OPEN_READWRITE,
        ).use {
            it.execSQL("ALTER TABLE ingredients DROP COLUMN quantityMax")
            it.version = 12
        }
        val db = DatabaseModule.provideDatabase(context)
        val line = db.recipeDao().getByIdOnce("r")!!.ingredients.single()
        assertEquals(4.0, line.quantity)
        assertEquals(null, line.quantityMax)
        db.close()
        context.deleteDatabase("opencook.db")
        Unit
    }
}
