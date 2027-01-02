/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.lifecycleScope
import com.food.opencook.R
import com.food.opencook.ui.theme.AccentStore
import com.food.opencook.ui.theme.OpenCookTheme
import com.food.opencook.ui.theme.Spacing
import com.food.opencook.ui.theme.ThemeMode
import com.food.opencook.ui.theme.ThemeModeStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Opens from a long press on the widget: how transparent it is, and light, dark or system. */
class ForkWidgetSettingsActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) return finish()
        val result = Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
        setResult(Activity.RESULT_CANCELED, result)
        val current = WidgetSettingsStore.load(this, id)
        lifecycleScope.launch {
            val dynamicColor = widgetEntryPoint(applicationContext).settings().dynamicColor.first()
            setContent {
                OpenCookTheme(
                    darkTheme = ThemeModeStore.mode(this@ForkWidgetSettingsActivity).isDark(),
                    dynamicColor = dynamicColor,
                    accent = AccentStore.accent(this@ForkWidgetSettingsActivity),
                ) {
                    Surface(Modifier.fillMaxSize()) {
                        Settings(current) { chosen ->
                            WidgetSettingsStore.save(applicationContext, id, chosen)
                            lifecycleScope.launch {
                                ForkShoppingWidget.refresh(applicationContext)
                                setResult(Activity.RESULT_OK, result)
                                finish()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Settings(current: WidgetSettings, onSave: (WidgetSettings) -> Unit) {
    var transparency by rememberSaveable { mutableFloatStateOf(current.transparency.toFloat()) }
    var mode by rememberSaveable { mutableStateOf(current.mode) }
    Column(
        Modifier.fillMaxWidth().safeDrawingPadding().padding(Spacing.screen),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        Text(stringResource(R.string.widget_settings), style = MaterialTheme.typography.titleLarge)
        Text(stringResource(R.string.widget_appearance), style = MaterialTheme.typography.titleMedium)
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            ThemeMode.entries.forEachIndexed { index, entry ->
                SegmentedButton(
                    selected = mode == entry,
                    onClick = { mode = entry },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = ThemeMode.entries.size),
                ) { Text(stringResource(entry.label)) }
            }
        }
        Text(
            stringResource(R.string.widget_transparency, transparency.roundToInt()),
            style = MaterialTheme.typography.titleMedium,
        )
        Slider(value = transparency, onValueChange = { transparency = it }, valueRange = 0f..100f)
        Button(
            onClick = { onSave(WidgetSettings(mode, transparency.roundToInt())) },
            modifier = Modifier.fillMaxWidth(),
        ) { Text(stringResource(R.string.widget_save)) }
    }
}
