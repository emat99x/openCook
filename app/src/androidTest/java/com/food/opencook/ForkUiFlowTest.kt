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
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.test.performScrollTo
import com.food.opencook.repository.ShoppingRepository
import com.food.opencook.ui.theme.ThemeMode
import com.food.opencook.util.ForkCrashLog
import com.food.opencook.widget.ForkShoppingWidget
import com.food.opencook.widget.ForkWidgetSettingsActivity
import com.food.opencook.widget.WidgetSettingsStore
import kotlinx.coroutines.flow.first
import org.junit.Assert.assertTrue
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import javax.inject.Inject

/** openCook fork: taps through recipe view, editor, selection, the log pages and the widget. */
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
    @Inject lateinit var shopping: ShoppingRepository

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

    /** For an entry further down a scrolling page. */
    private fun tapScrolled(text: String) {
        waitFor(text)
        compose.onAllNodes(hasText(text)).onFirst().performScrollTo().performClick()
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
    fun debugLogAndUpdateLog() {
        val before = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { _, _ -> }
        ForkCrashLog.install(context, "test")
        Thread.getDefaultUncaughtExceptionHandler()!!.uncaughtException(Thread.currentThread(), IllegalStateException("boom-123"))
        Thread.setDefaultUncaughtExceptionHandler(before)
        closeWhatsNew()
        tap("More")
        tapScrolled("Debug")
        tap("View log")
        waitFor("boom-123")
        tap("Copy")
        waitFor("Log copied")
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        waitFor("Log for finding crashes")
        compose.waitForIdle()
        scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        tapScrolled("About")
        waitFor("openCook 0.5+4")
        tap("Update log")
        waitFor("0.5.4-dev(5)")
        waitFor("Pre-release")
        tap("0.5.4-dev(3)")
    }

    @Test
    fun widgetShowsAndTicksTheList() {
        runBlocking { shopping.addItem("Bananas", 3.0, null, manual = true) }
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(
            instrumentation.uiAutomation.executeShellCommand(command),
        ).use { it.readBytes() }
        shell("appwidget grantbind --package ${context.packageName} --user 0")
        val manager = AppWidgetManager.getInstance(context)
        val host = AppWidgetHost(context, 77)
        val id = host.allocateAppWidgetId()
        assertTrue(manager.bindAppWidgetIdIfAllowed(id, ComponentName(context, ForkShoppingWidget::class.java)))
        try {
            var view: AppWidgetHostView? = null
            scenario.onActivity { activity ->
                host.startListening()
                view = host.createView(activity, id, manager.getAppWidgetInfo(id))
                activity.addContentView(view, ViewGroup.LayoutParams(900, 900))
            }
            runBlocking { ForkShoppingWidget.refresh(context) }
            fun texts(v: View): List<String> = when (v) {
                is TextView -> listOf(v.text.toString())
                is ViewGroup -> (0 until v.childCount).flatMap { texts(v.getChildAt(it)) }
                else -> emptyList()
            }
            fun waitUntil(what: () -> Boolean) {
                val end = System.currentTimeMillis() + 15_000
                var done = false
                while (!done && System.currentTimeMillis() < end) {
                    instrumentation.runOnMainSync { done = what() }
                    if (!done) Thread.sleep(200)
                }
                assertTrue("widget shows: " + texts(view!!), done)
            }
            waitUntil { "3 Bananas" in texts(view!!) }
            instrumentation.runOnMainSync { view!!.findViewById<View>(R.id.fork_widget_row).performClick() }
            compose.waitUntil(15_000) { runBlocking { shopping.observeItems().first().single().checked } }

            ActivityScenario.launch<ForkWidgetSettingsActivity>(
                Intent(context, ForkWidgetSettingsActivity::class.java)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id),
            ).use {
                tap("Dark")
                tap("Save")
                compose.waitUntil(15_000) { WidgetSettingsStore.load(context, id).mode == ThemeMode.DARK }
            }
        } finally {
            host.deleteHost()
        }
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
