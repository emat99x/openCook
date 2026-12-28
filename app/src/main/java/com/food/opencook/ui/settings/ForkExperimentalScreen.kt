/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.settings

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderZip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.R
import com.food.opencook.ui.recipeimport.ImportState
import com.food.opencook.ui.recipeimport.ImportViewModel
import com.food.opencook.ui.theme.Spacing

const val EXPERIMENTAL_ROUTE = "settings_experimental"

/** More → Experimental features: imports from the app "Mein Kochbuch". */
@Composable
fun ForkExperimentalScreen(onBack: () -> Unit, viewModel: ImportViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val running = state is ImportState.Running

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.importFromUri(uri, limit = null)
    }
    // Leaving the page would cancel a running import, so hold it and keep the screen on.
    BackHandler(enabled = running) {}
    val view = LocalView.current
    DisposableEffect(running) {
        view.keepScreenOn = running
        onDispose { view.keepScreenOn = false }
    }

    SettingsSubScreen(stringResource(R.string.experimental_title), { if (!running) onBack() }) {
        SettingsIntro(stringResource(R.string.mk_intro))
        SettingsRow(
            icon = Icons.Outlined.FolderZip,
            title = stringResource(R.string.mk_backup_title),
            subtitle = stringResource(R.string.mk_backup_subtitle),
            onClick = if (running) null else ({ picker.launch(arrayOf("*/*")) }),
            showChevron = true,
        )
        SettingsRow(
            icon = Icons.Outlined.Description,
            title = stringResource(R.string.mk_recipe_title),
            subtitle = stringResource(R.string.mk_recipe_subtitle),
            onClick = if (running) null else ({ picker.launch(arrayOf("*/*")) }),
            showChevron = true,
        )

        val message = when (val s = state) {
            is ImportState.Running -> stringResource(R.string.mk_running, s.done, s.total)
            is ImportState.Done -> stringResource(R.string.import_done, s.imported, s.skipped)
            is ImportState.Error -> stringResource(R.string.import_error, s.message)
            ImportState.Idle -> null
        }
        if (running) LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = Spacing.screen))
        message?.let {
            Text(
                it,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = Spacing.screen, vertical = Spacing.md),
            )
        }
    }
}
