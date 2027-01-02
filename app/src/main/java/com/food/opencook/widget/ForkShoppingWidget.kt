/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.food.opencook.MainActivity
import com.food.opencook.R
import com.food.opencook.data.local.entity.ShoppingItemEntity
import com.food.opencook.data.settings.SettingsRepository
import com.food.opencook.repository.GroceryOverrideRepository
import com.food.opencook.repository.PantryRepository
import com.food.opencook.repository.ShoppingRepository
import com.food.opencook.util.GroceryCategories
import com.food.opencook.util.GroceryCategory
import com.food.opencook.util.IngredientMatch
import com.food.opencook.util.ShoppingContributions
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ForkWidgetEntryPoint {
    fun shopping(): ShoppingRepository
    fun pantry(): PantryRepository
    fun overrides(): GroceryOverrideRepository
    fun settings(): SettingsRepository
}

internal fun widgetEntryPoint(context: Context): ForkWidgetEntryPoint =
    EntryPointAccessors.fromApplication(context.applicationContext, ForkWidgetEntryPoint::class.java)

/** A tap on the widget's title asks the app to show the shopping list. */
object ForkWidgetOpen {
    const val EXTRA = "fork_open_shopping"
    val shopping = MutableStateFlow(false)
}

/** One line of the widget: an aisle heading or something to buy. */
sealed interface WidgetLine {
    data class Aisle(val category: GroceryCategory) : WidgetLine
    data class Item(val id: String, val text: String, val checked: Boolean) : WidgetLine
}

object ForkShoppingLines {
    /** The list as the app shows it: pantry-covered recipe lines left out, sorted by aisle. */
    fun of(
        items: List<ShoppingItemEntity>,
        pantry: Set<String>,
        overrides: Map<String, GroceryCategory>,
    ): List<WidgetLine> {
        val visible = items.filterNot { !it.manual && IngredientMatch.containsLike(pantry, it.text) }
        return GroceryCategories.sections(
            visible.groupBy { GroceryCategories.categorize(it.text, overrides) },
            includeEmpty = false,
        ).flatMap { (category, list) ->
            listOf(WidgetLine.Aisle(category)) + list.map { item ->
                val amount = ShoppingContributions.amountText(item)
                WidgetLine.Item(item.id, listOfNotNull(amount, item.text).joinToString(" "), item.checked)
            }
        }
    }

    fun load(context: Context): List<WidgetLine> = runBlocking {
        val app = widgetEntryPoint(context)
        of(
            app.shopping().observeItems().first(),
            app.pantry().observeItems().first().map { it.name.lowercase().trim() }.toSet(),
            app.overrides().observeOverrides().first(),
        )
    }
}

/** The shopping list on the home screen. */
class ForkShoppingWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        inBackground { ids.forEach { draw(context, manager, it) } }
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        ids.forEach { WidgetSettingsStore.remove(context, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            ACTION_ROW -> {
                val id = intent.getStringExtra(EXTRA_ITEM) ?: return
                val checked = intent.getBooleanExtra(EXTRA_CHECKED, false)
                inBackground {
                    widgetEntryPoint(context).shopping().setChecked(id, checked)
                    refresh(context)
                }
            }
            else -> super.onReceive(context, intent)
        }
    }

    /** Keeps the broadcast alive while the database is read or written. */
    private fun inBackground(block: suspend () -> Unit) {
        val pending = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                block()
            } finally {
                pending?.finish()
            }
        }
    }

    companion object {
        private const val ACTION_ROW = "com.food.opencook.widget.CHECK"
        const val EXTRA_ITEM = "item"
        const val EXTRA_CHECKED = "checked"

        private fun ids(context: Context, manager: AppWidgetManager): IntArray =
            manager.getAppWidgetIds(ComponentName(context, ForkShoppingWidget::class.java))

        /** Redraws every widget after the list, the pantry or the look has changed. */
        suspend fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = ids(context, manager)
            if (ids.isEmpty()) return
            ids.forEach { draw(context, manager, it) }
            @Suppress("DEPRECATION")
            manager.notifyAppWidgetViewDataChanged(ids, R.id.fork_widget_list)
        }

        suspend fun draw(context: Context, manager: AppWidgetManager, id: Int) {
            val settings = WidgetSettingsStore.load(context, id)
            val colors = WidgetColors(context, settings.mode, widgetEntryPoint(context).settings().dynamicColor.first())
            val views = RemoteViews(context.packageName, R.layout.fork_widget_shopping)

            colors.set(views, R.id.fork_widget_background, "setColorFilter") { surfaceContainerLow }
            views.setInt(R.id.fork_widget_background, "setImageAlpha", settings.alpha)
            colors.set(views, R.id.fork_widget_title, "setTextColor") { primary }
            colors.set(views, R.id.fork_widget_empty, "setTextColor") { onSurfaceVariant }

            val adapter = Intent(context, ForkShoppingWidgetService::class.java)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            adapter.data = Uri.parse(adapter.toUri(Intent.URI_INTENT_SCHEME))
            @Suppress("DEPRECATION")
            views.setRemoteAdapter(R.id.fork_widget_list, adapter)
            views.setEmptyView(R.id.fork_widget_list, R.id.fork_widget_empty)

            val open = Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(ForkWidgetOpen.EXTRA, true)
            views.setOnClickPendingIntent(
                R.id.fork_widget_title,
                PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
            )
            // Each row fills in which item it is, so the template has to stay mutable.
            val check = Intent(context, ForkShoppingWidget::class.java).setAction(ACTION_ROW)
            views.setPendingIntentTemplate(
                R.id.fork_widget_list,
                PendingIntent.getBroadcast(context, 0, check, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE),
            )
            manager.updateAppWidget(id, views)
        }
    }
}
