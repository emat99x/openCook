/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.ui.recipes

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.food.opencook.BuildConfig
import com.food.opencook.R
import com.food.opencook.data.backup.backupFileName
import com.food.opencook.data.export.RecipeArchive
import com.food.opencook.data.local.dao.RecipeDao
import com.food.opencook.data.settings.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject

@HiltViewModel
class SelectionShareViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val recipeDao: RecipeDao,
    private val settings: SettingsRepository,
    private val json: Json,
) : ViewModel() {

    var busy by mutableStateOf(false)
        private set

    fun share(ids: Set<String>, onReady: (File) -> Unit, onError: () -> Unit) {
        if (busy || ids.isEmpty()) return
        busy = true
        viewModelScope.launch {
            val file = runCatching {
                withContext(Dispatchers.IO) {
                    val recipes = ids.mapNotNull { recipeDao.getByIdOnce(it) }
                        .sortedBy { it.recipe.name.orEmpty().lowercase() }
                    val dir = File(context.cacheDir, "shared_recipes")
                    dir.deleteRecursively()
                    dir.mkdirs()
                    File(dir, backupFileName().replace("backup", "recipes")).also { target ->
                        target.outputStream().use {
                            RecipeArchive.write(it, recipes, json, BuildConfig.VERSION_NAME, settings.householdNameOnce())
                        }
                    }
                }
            }.getOrNull()
            busy = false
            if (file != null) onReady(file) else onError()
        }
    }
}

/** Share button of the recipe list's selection bar. */
@Composable
fun SelectionShareButton(ids: Set<String>, viewModel: SelectionShareViewModel = hiltViewModel()) {
    val context = LocalContext.current
    val failed = stringResource(R.string.share_selection_failed)
    val title = stringResource(R.string.share_selection)
    IconButton(
        enabled = ids.isNotEmpty() && !viewModel.busy,
        onClick = {
            viewModel.share(
                ids,
                onReady = { file ->
                    val uri = FileProvider.getUriForFile(context, context.packageName + ".forkfiles", file)
                    val send = Intent(Intent.ACTION_SEND).apply {
                        type = "application/zip"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newRawUri(file.name, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(send, title))
                },
                onError = { Toast.makeText(context, failed, Toast.LENGTH_LONG).show() },
            )
        },
    ) {
        if (viewModel.busy) {
            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
        } else {
            Icon(Icons.Outlined.Share, contentDescription = title)
        }
    }
}
