/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.widget

import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.food.opencook.R
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/** Feeds the rows of the shopping list widget. */
class ForkShoppingWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsFactory =
        Rows(applicationContext, intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0))

    private class Rows(private val context: Context, private val widgetId: Int) : RemoteViewsFactory {
        private var lines: List<WidgetLine> = emptyList()
        private lateinit var colors: WidgetColors

        override fun onCreate() = Unit
        override fun onDestroy() = Unit

        // Runs on a binder thread, where waiting for the database is allowed.
        override fun onDataSetChanged() {
            val dynamic = runBlocking { widgetEntryPoint(context).settings().dynamicColor.first() }
            colors = WidgetColors(context, WidgetSettingsStore.load(context, widgetId).mode, dynamic)
            lines = ForkShoppingLines.load(context)
        }

        override fun getCount(): Int = lines.size
        override fun getViewTypeCount(): Int = 2
        override fun hasStableIds(): Boolean = false
        override fun getItemId(position: Int): Long = position.toLong()
        override fun getLoadingView(): RemoteViews? = null

        override fun getViewAt(position: Int): RemoteViews? = when (val line = lines.getOrNull(position)) {
            null -> null
            is WidgetLine.Aisle -> RemoteViews(context.packageName, R.layout.fork_widget_header).apply {
                setTextViewText(R.id.fork_widget_header, "${line.category.emoji} ${context.getString(line.category.labelRes)}")
                colors.set(this, R.id.fork_widget_header, "setTextColor") { onSurfaceVariant }
            }
            is WidgetLine.Item -> RemoteViews(context.packageName, R.layout.fork_widget_item).apply {
                setTextViewText(R.id.fork_widget_text, line.text)
                colors.set(this, R.id.fork_widget_text, "setTextColor") { if (line.checked) onSurfaceVariant else onSurface }
                setInt(
                    R.id.fork_widget_text, "setPaintFlags",
                    if (line.checked) Paint.STRIKE_THRU_TEXT_FLAG or Paint.ANTI_ALIAS_FLAG else Paint.ANTI_ALIAS_FLAG,
                )
                setImageViewResource(
                    R.id.fork_widget_box,
                    if (line.checked) R.drawable.fork_widget_checked else R.drawable.fork_widget_unchecked,
                )
                colors.set(this, R.id.fork_widget_box, "setColorFilter") { primary }
                setOnClickFillInIntent(
                    R.id.fork_widget_row,
                    Intent().putExtra(ForkShoppingWidget.EXTRA_ITEM, line.id)
                        .putExtra(ForkShoppingWidget.EXTRA_CHECKED, !line.checked),
                )
            }
        }
    }
}
