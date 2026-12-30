/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.food.opencook.R

private const val ISSUES_URL = "https://github.com/ematlabs/openCook/issues"

/** More → Report a bug or suggest a change. */
@Composable
fun ForkFeedbackRow() {
    val context = LocalContext.current
    SettingsRow(
        icon = Icons.Outlined.BugReport,
        title = stringResource(R.string.feedback_title),
        subtitle = stringResource(R.string.feedback_hint),
        // No browser (kiosk, work profile) must not crash the app.
        onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ISSUES_URL))) } },
        showChevron = true,
    )
}
