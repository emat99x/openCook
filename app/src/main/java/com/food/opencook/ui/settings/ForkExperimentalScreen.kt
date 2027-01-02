/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.food.opencook.R
import com.food.opencook.data.update.UpdateChannelStore

const val EXPERIMENTAL_ROUTE = "settings_experimental"

/** More → Experimental features. */
@Composable
fun ForkExperimentalScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var preReleases by remember { mutableStateOf(UpdateChannelStore.preReleases(context)) }
    val set = { enabled: Boolean ->
        preReleases = enabled
        UpdateChannelStore.setPreReleases(context, enabled)
    }

    SettingsSubScreen(stringResource(R.string.experimental_title), onBack) {
        SettingsRow(
            icon = Icons.Outlined.NewReleases,
            title = stringResource(R.string.update_prereleases),
            subtitle = stringResource(R.string.update_prereleases_hint),
            onClick = { set(!preReleases) },
            trailing = { Switch(checked = preReleases, onCheckedChange = set) },
        )
        IngredientCheckRow()
    }
}
