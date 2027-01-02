/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.food.opencook.data.local.entity.MessageEntity

/** openCook fork: what leaving a household removes, and what stays (the recipes). */
@Dao
interface ForkHouseholdDao {
    @Query("DELETE FROM shopping_items")
    suspend fun deleteShopping()

    @Query("DELETE FROM pantry_items")
    suspend fun deletePantry()

    @Query("DELETE FROM meal_plan")
    suspend fun deleteMealPlan()

    @Query("DELETE FROM meal_days")
    suspend fun deleteMealDays()

    @Query("DELETE FROM grocery_overrides")
    suspend fun deleteGroceryOverrides()

    @Query("DELETE FROM ingredient_links")
    suspend fun deleteIngredientLinks()

    @Query("DELETE FROM jobs")
    suspend fun deleteJobs()

    @Query("DELETE FROM product_cache")
    suspend fun deleteProductCache()

    /** The recipes' own history stays, so they still reach the next household. */
    @Query("DELETE FROM messages WHERE dataset NOT IN (:keep)")
    suspend fun deleteMessagesExcept(keep: List<String>)

    @Query("SELECT localPath FROM images WHERE localPath IS NOT NULL")
    suspend fun imagePaths(): List<String>

    @Transaction
    suspend fun keepOnlyRecipes(keepDatasets: List<String>) {
        deleteShopping()
        deletePantry()
        deleteMealPlan()
        deleteMealDays()
        deleteGroceryOverrides()
        deleteIngredientLinks()
        deleteJobs()
        deleteProductCache()
        deleteMessagesExcept(keepDatasets)
    }

    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()

    @Insert
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Transaction
    suspend fun replaceMessages(messages: List<MessageEntity>) {
        deleteAllMessages()
        insertMessages(messages)
    }
}
