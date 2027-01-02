/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.widget

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.widget.RemoteViews
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.toArgb
import com.food.opencook.ui.theme.AccentStore
import com.food.opencook.ui.theme.DarkColors
import com.food.opencook.ui.theme.LightColors
import com.food.opencook.ui.theme.ThemeMode
import com.food.opencook.ui.theme.withAccent

/** What one widget on the home screen is set to. */
data class WidgetSettings(val mode: ThemeMode = ThemeMode.SYSTEM, val transparency: Int = 0) {
    /** Opacity of the background, 0–255. */
    val alpha: Int get() = (100 - transparency.coerceIn(0, 100)) * 255 / 100
}

object WidgetSettingsStore {
    private fun prefs(context: Context) = context.getSharedPreferences("fork_widget", Context.MODE_PRIVATE)

    fun load(context: Context, id: Int): WidgetSettings {
        val p = prefs(context)
        val mode = ThemeMode.entries.firstOrNull { it.name == p.getString("mode_$id", null) } ?: ThemeMode.SYSTEM
        return WidgetSettings(mode, p.getInt("transparency_$id", 0))
    }

    fun save(context: Context, id: Int, settings: WidgetSettings) =
        prefs(context).edit().putString("mode_$id", settings.mode.name)
            .putInt("transparency_$id", settings.transparency).apply()

    fun remove(context: Context, id: Int) =
        prefs(context).edit().remove("mode_$id").remove("transparency_$id").apply()
}

/**
 * The app's colours for a widget: [light] and [dark] are the two schemes the widget can show;
 * for a fixed mode both are the same one.
 */
class WidgetColors(context: Context, mode: ThemeMode, dynamicColor: Boolean) {
    private val light: ColorScheme
    private val dark: ColorScheme
    private val night =
        context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

    init {
        fun scheme(isDark: Boolean): ColorScheme = when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S ->
                if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            isDark -> DarkColors.withAccent(AccentStore.accent(context), true)
            else -> LightColors.withAccent(AccentStore.accent(context), false)
        }
        light = scheme(mode == ThemeMode.DARK)
        dark = scheme(mode != ThemeMode.LIGHT)
    }

    /** Sets a colour that, on Android 12 and newer, follows the phone's light/dark switch itself. */
    fun set(views: RemoteViews, viewId: Int, method: String, color: ColorScheme.() -> androidx.compose.ui.graphics.Color) {
        val day = light.color().toArgb()
        val atNight = dark.color().toArgb()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) views.setColorInt(viewId, method, day, atNight)
        else views.setInt(viewId, method, if (night) atNight else day)
    }
}
