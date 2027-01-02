/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook

import android.app.LocaleManager
import android.content.Context
import android.content.Intent
import android.os.LocaleList
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.printToString
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import com.food.opencook.data.local.entity.IngredientEntity
import com.food.opencook.data.local.entity.InstructionEntity
import com.food.opencook.data.local.entity.RecipeEntity
import com.food.opencook.data.localization.LocalizedLists
import com.food.opencook.data.settings.SettingsRepository
import com.food.opencook.repository.RecipeRepository
import com.food.opencook.ui.showInstanceBanner
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import javax.inject.Inject

/** openCook fork: taps through recipe view, editor and selection. */
@OptIn(ExperimentalTestApi::class)
@HiltAndroidTest
class ForkUiFlowTest {

    private val hiltRule = HiltAndroidRule(this)
    private val compose = createEmptyComposeRule()

    @get:Rule
    val rules: RuleChain = RuleChain.outerRule(hiltRule).around(compose)

    @Inject lateinit var settings: SettingsRepository
    @Inject lateinit var recipes: RecipeRepository
    @Inject lateinit var localizedLists: LocalizedLists

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var scenario: ActivityScenario<MainActivity>

    @Before
    fun setUp() {
        hiltRule.inject()
        showInstanceBanner = false
        context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags("en")
        runBlocking {
            localizedLists.loadStatic()
            settings.setContentLanguage("en")
            localizedLists.reload()
            settings.setLocalOnly(true)
            settings.setHouseholdSize(2)
            save("b", "Sauce", IngredientEntity("b0", "b", 0, 1.0, "l", "Milk"))
            save("a", "Testdish", IngredientEntity("a0", "a", 0, 4.0, null, "Eggs", quantityMax = 6.0))
        }
        scenario = ActivityScenario.launch(
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    @After
    fun tearDown() {
        if (::scenario.isInitialized) scenario.close()
    }

    private suspend fun save(id: String, name: String, line: IngredientEntity) {
        recipes.saveRecipe(
            RecipeEntity(id = id, name = name, servings = 4, createdAt = 1, updatedAt = 1),
            listOf(line),
            listOf(InstructionEntity("$id-s", id, 0, "Stir well")),
            null,
            emptyList(),
        )
    }

    private fun waitFor(text: String) = compose.waitUntilAtLeastOneExists(hasText(text, substring = true), 15_000)

    private fun tap(text: String) {
        waitFor(text)
        compose.onAllNodes(hasText(text)).onFirst().performClick()
    }

    private fun tapIcon(description: String) {
        try {
            compose.waitUntilAtLeastOneExists(hasContentDescription(description), 15_000)
        } catch (e: androidx.compose.ui.test.ComposeTimeoutException) {
            // Says what is on the screen instead.
            throw AssertionError("No '$description' in:\n" + screen(), e)
        }
        compose.onAllNodes(hasContentDescription(description)).onFirst().performClick()
    }

    private fun screen(): String = compose.onAllNodes(isRoot()).fetchSemanticsNodes().indices.joinToString("\n") {
        compose.onAllNodes(isRoot())[it].printToString()
    }.lines().filter { "Text" in it || "ContentDescription" in it }.joinToString("; ") { it.trim(' ', '|', '-') }

    private fun closeWhatsNew() {
        compose.waitForIdle()
        val ok = compose.onAllNodes(hasText("OK"))
        if (ok.fetchSemanticsNodes().isNotEmpty()) ok.onFirst().performClick()
    }

    @Test
    fun recipeViewAndEditor() {
        closeWhatsNew()
        tap("Recipes")
        tap("Testdish")
        waitFor("Ingredients for")
        waitFor("4-6 Eggs")
        tap("+")
        waitFor("5-7.5 Eggs")

        tapIcon("Edit")
        tap("Next")
        tapIcon("Link a recipe")
        tap("Sauce")
        tapIcon("Remove link")
        compose.waitUntilAtLeastOneExists(hasContentDescription("Link a recipe"), 15_000)
        waitFor("Eggs")
        waitFor("4-6")

        tap("Next")
        tapIcon("Remove")
        waitFor("Delete step 1?")
        tap("Cancel")
        waitFor("Stir well")
        tapIcon("Remove")
        tap("Delete")
        compose.waitUntilDoesNotExist(hasText("Stir well"), 15_000)
    }

    @Test
    fun copyFromTheSelection() {
        closeWhatsNew()
        tap("Recipes")
        waitFor("Testdish")
        compose.onAllNodes(hasText("Testdish")).onFirst().performTouchInput { longClick() }
        tapIcon("Edit")
        tap("Copy recipe")
        compose.waitUntil(15_000) { runBlocking { recipes.getAllRecipesOnce().size == 3 } }
        val copy = runBlocking { recipes.getAllRecipesOnce() }.single { it.recipe.name == "Testdish (copy)" }
        assertEquals(6.0, copy.ingredients.single().quantityMax)
        assertEquals("Stir well", copy.instructions.single().text)
    }

    @Test
    fun ingredientCheckCorrectsWhatIsSelected() {
        runBlocking { save("c", "Soup", IngredientEntity("c0", "c", 0, null, null, "2-3 EL Oil")) }
        closeWhatsNew()
        tap("More")
        tap("Experimental features")
        tap("Check ingredients")
        waitFor("2-3 EL Oil")
        tap("Select all")
        tap("Correct (1)")
        compose.waitUntil(15_000) { runBlocking { recipes.getRecipeOnce("c")!!.ingredients.single().unit == "EL" } }
        val line = runBlocking { recipes.getRecipeOnce("c") }!!.ingredients.single()
        assertEquals("Oil", line.name)
        assertEquals(2.0, line.quantity)
        assertEquals(3.0, line.quantityMax)
    }
}
