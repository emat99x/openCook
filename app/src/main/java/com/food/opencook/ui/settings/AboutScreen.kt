/*
 *  openCook
 *  Copyright (C) 2026 olie.xdev <olie.xdeveloper@googlemail.com>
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

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ForkRight
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.food.opencook.BuildConfig
import com.food.opencook.R

private const val REPO_URL = "https://github.com/oliexdev/openCook"
private const val FORK_URL = "https://github.com/ematlabs/openCook"
private const val LICENSE_URL = "https://www.gnu.org/licenses/gpl-3.0.html"

// openCook fork: the original version this fork is built on. Update after merging upstream (FORK.md).
private const val UPSTREAM_BASE = "0.5+4 (e4616fa)"

const val UPDATE_LOG_ROUTE = "settings_update_log"

@Composable
fun AboutScreen(onBack: () -> Unit, onOpenUpdateLog: () -> Unit = {}) {
    val context = LocalContext.current

    fun open(url: String) {
        // A phone with no browser is unusual but possible (kiosk/work profile) — don't crash.
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
            .onFailure { if (it !is ActivityNotFoundException) throw it }
    }

    SettingsSubScreen(stringResource(R.string.settings_about), onBack) {
        SettingsIntro(stringResource(R.string.about_intro))

        SettingsRow(
            icon = Icons.Outlined.Info,
            title = stringResource(R.string.about_version),
            subtitle = BuildConfig.VERSION_NAME,
        )
        SettingsRow(
            icon = Icons.Outlined.History,
            title = stringResource(R.string.changelog_title),
            subtitle = stringResource(R.string.changelog_subtitle),
            onClick = onOpenUpdateLog,
            showChevron = true,
        )
        SettingsRow(
            icon = Icons.Outlined.Gavel,
            title = stringResource(R.string.about_license),
            subtitle = stringResource(R.string.about_license_subtitle),
            onClick = { open(LICENSE_URL) },
            showChevron = true,
        )
        SettingsRow(
            icon = Icons.Outlined.Code,
            title = stringResource(R.string.about_source),
            subtitle = stringResource(R.string.about_source_fork_subtitle),
            onClick = { open(FORK_URL) },
            showChevron = true,
        )
        SettingsRow(
            icon = Icons.Outlined.ForkRight,
            title = stringResource(R.string.about_fork),
            subtitle = stringResource(R.string.about_fork_subtitle, UPSTREAM_BASE),
            onClick = { open(REPO_URL) },
            showChevron = true,
        )
        SettingsRow(
            icon = Icons.Outlined.Lock,
            title = stringResource(R.string.about_privacy),
            subtitle = stringResource(R.string.about_privacy_subtitle),
        )
    }
}
