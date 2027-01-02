package com.food.opencook

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.food.opencook.di.DatabaseModule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** An installed version 11 database with a recipe survives the update to 12. */
@RunWith(AndroidJUnit4::class)
class ForkMigrationTest {
    @Test
    fun from11To12() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("opencook.db")
        DatabaseModule.provideDatabase(context).apply {
            openHelper.writableDatabase.apply {
                execSQL("INSERT INTO recipes (id, name, createdAt, updatedAt) VALUES ('r', 'Alt', 1, 1)")
                execSQL("INSERT INTO ingredients (id, recipeId, position, name) VALUES ('i', 'r', 0, 'Mehl')")
                execSQL("ALTER TABLE ingredients DROP COLUMN linkedRecipeId")
                execSQL("PRAGMA user_version = 11")
            }
            close()
        }
        val db = DatabaseModule.provideDatabase(context)
        db.openHelper.writableDatabase.query("SELECT name, linkedRecipeId FROM ingredients").use {
            assertTrue(it.moveToFirst())
            assertEquals("Mehl", it.getString(0))
            assertTrue(it.isNull(1))
        }
        db.close()
    }
}
