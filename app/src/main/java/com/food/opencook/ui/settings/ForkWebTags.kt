/*
 *  openCook
 *  Copyright (C) 2026 ematlabs
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.food.opencook.ui.settings

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Sell
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.food.opencook.R

/** Whether a web import offers the page's tags. Off: no tags are taken over. On by default. */
object WebTagSetting {
    private fun prefs(context: Context) = context.getSharedPreferences("fork_web_import", Context.MODE_PRIVATE)
    fun ask(context: Context): Boolean = prefs(context).getBoolean("ask_tags", true)
    fun setAsk(context: Context, value: Boolean) = prefs(context).edit().putBoolean("ask_tags", value).apply()
}

/** More → General. */
@Composable
fun ForkWebTagRow() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(WebTagSetting.ask(context)) }
    val set = { value: Boolean ->
        WebTagSetting.setAsk(context, value)
        enabled = value
    }
    SettingsRow(
        icon = Icons.Outlined.Sell,
        title = stringResource(R.string.web_tags_setting),
        subtitle = stringResource(R.string.web_tags_setting_hint),
        onClick = { set(!enabled) },
        trailing = { Switch(checked = enabled, onCheckedChange = set) },
    )
}
