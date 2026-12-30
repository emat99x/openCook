/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook

import androidx.compose.ui.graphics.luminance
import com.food.opencook.ui.theme.Accent
import com.food.opencook.ui.theme.LightColors
import com.food.opencook.ui.theme.withAccent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForkAccentTest {
    @Test
    fun defaultStaysAsDesigned() {
        assertEquals(LightColors.background, LightColors.withAccent(Accent.TERRACOTTA, false).background)
    }

    @Test
    fun backgroundsFollowTheAccentAtTheSameLightness() {
        val blue = LightColors.withAccent(Accent.BLUE, false)
        assertTrue(blue.background.blue > blue.background.red)
        assertTrue(blue.surfaceContainerHighest.blue > blue.surfaceContainerHighest.red)
        assertEquals(
            LightColors.surfaceContainerHighest.luminance(),
            blue.surfaceContainerHighest.luminance(),
            0.03f,
        )
    }
}
