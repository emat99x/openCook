/*
 * openCook (modified fork, github.com/emat99x/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.ui.theme

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.food.opencook.R

/** The accent colours to pick from. [light] is used on light, [dark] on dark backgrounds. */
enum class Accent(@StringRes val label: Int, val light: Color, val dark: Color) {
    TERRACOTTA(R.string.accent_terracotta, Color(0xFF993F19), Color(0xFFEE9A6F)),
    PETROL(R.string.accent_petrol, Color(0xFF2C6666), Color(0xFF8FD0CE)),
    BLUE(R.string.accent_blue, Color(0xFF1F5E9E), Color(0xFF9FCAF5)),
    VIOLET(R.string.accent_violet, Color(0xFF6A4A9C), Color(0xFFD0BCFF)),
    RASPBERRY(R.string.accent_raspberry, Color(0xFF9C2F5B), Color(0xFFFFB0C8)),
    RED(R.string.accent_red, Color(0xFFA32C2C), Color(0xFFFFB3AC)),
    GREEN(R.string.accent_green, Color(0xFF3B6B2A), Color(0xFFA9D594)),
    SLATE(R.string.accent_slate, Color(0xFF4A5A66), Color(0xFFB8C8D6)),
}

/** The app's colours with another accent; the default one stays exactly as designed. */
fun ColorScheme.withAccent(accent: Accent, darkTheme: Boolean): ColorScheme {
    if (accent == Accent.TERRACOTTA) return this
    val main = if (darkTheme) accent.dark else accent.light
    val container = if (darkTheme) lerp(accent.light, Color.Black, 0.25f) else lerp(accent.light, Color.White, 0.85f)
    val onContainer = if (darkTheme) lerp(accent.dark, Color.White, 0.6f) else lerp(accent.light, Color.Black, 0.45f)
    return copy(
        primary = main,
        onPrimary = if (darkTheme) lerp(accent.light, Color.Black, 0.55f) else Color.White,
        primaryContainer = container,
        onPrimaryContainer = onContainer,
        secondaryContainer = container,
        onSecondaryContainer = onContainer,
        surfaceTint = main,
    )
}

object AccentStore {
    private const val FILE = "fork_appearance"
    private const val KEY = "accent"

    private val state = mutableStateOf<Accent?>(null)

    fun accent(context: Context): Accent = state.value ?: context
        .getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, null)
        .let { stored -> Accent.entries.firstOrNull { it.name == stored } ?: Accent.TERRACOTTA }

    fun set(context: Context, accent: Accent) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putString(KEY, accent.name).apply()
        state.value = accent
    }
}
