/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 *
 *  The layout (a timeline with one node per version, entries that fold open and a mark on the
 *  installed one) is inspired by the update log of Morphe Manager
 *  (https://github.com/MorpheApp/morphe-manager). No code or graphics are taken from it.
 */

package com.food.opencook.ui.settings

import android.content.Context
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Autorenew
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.food.opencook.BuildConfig
import com.food.opencook.R
import com.food.opencook.data.update.ForkChangelog
import com.food.opencook.data.update.LogRelease
import com.food.opencook.data.update.LogSection
import com.food.opencook.ui.theme.Spacing
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/** All versions of the fork, the newest first, translated where a translation exists. */
@Composable
fun rememberUpdateLog(): List<LogRelease> {
    val context = LocalContext.current
    val whatsNew = stringResource(R.string.whats_new_text)
    val since = stringResource(R.string.whats_new_since)
    return remember(whatsNew, since) { ForkChangelog.translate(readChangelog(context), whatsNew, since) }
}

private fun readChangelog(context: Context): List<LogRelease> = runCatching {
    ForkChangelog.parse(context.assets.open(ForkChangelog.ASSET).bufferedReader().use { it.readText() })
}.getOrDefault(emptyList())

/** More → About → Update log. */
@Composable
fun UpdateLogScreen(onBack: () -> Unit) {
    val releases = rememberUpdateLog()
    SettingsSubScreen(stringResource(R.string.changelog_title), onBack) {
        UpdateTimeline(releases, Modifier.padding(horizontal = Spacing.screen))
    }
}

/** The versions along a line; a tap folds one open. The first and the installed one start open. */
@Composable
fun UpdateTimeline(releases: List<LogRelease>, modifier: Modifier = Modifier) {
    Column(modifier) {
        releases.forEachIndexed { index, release ->
            val installed = release.version == BuildConfig.VERSION_NAME
            var open by rememberSaveable(release.version) { mutableStateOf(index == 0 || installed) }
            TimelineRow(release, installed, last = index == releases.lastIndex, open = open) { open = !open }
        }
    }
}

@Composable
private fun TimelineRow(release: LogRelease, installed: Boolean, last: Boolean, open: Boolean, onToggle: () -> Unit) {
    val rail = MaterialTheme.colorScheme.outlineVariant
    val node = if (installed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Column(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                val x = if (rtl) size.width - 6.dp.toPx() else 6.dp.toPx()
                val y = 22.dp.toPx()
                if (!last) drawLine(rail, Offset(x, y), Offset(x, size.height + y), strokeWidth = 2.dp.toPx())
                drawCircle(node, radius = 6.dp.toPx(), center = Offset(x, y))
            }
            .padding(start = 24.dp)
            .animateContentSize(),
    ) {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
        ) {
            Column(Modifier.weight(1f)) {
                Text(release.version, style = MaterialTheme.typography.titleMedium)
                release.date?.let {
                    Text(
                        localDate(it),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            when {
                installed -> Mark(stringResource(R.string.changelog_installed))
                release.preRelease -> Mark(stringResource(R.string.changelog_prerelease))
            }
            Icon(
                if (open) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (open) {
            release.note?.let {
                Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = Spacing.sm))
            }
            release.sections.forEach { SectionCard(it) }
        }
    }
}

@Composable
private fun Mark(text: String) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
        Text(
            text,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
        )
    }
}

@Composable
private fun SectionCard(section: LogSection) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        modifier = Modifier.fillMaxWidth().padding(bottom = Spacing.sm),
    ) {
        Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            section.title?.let { title ->
                val (icon, label) = when (title) {
                    "Added" -> Icons.Outlined.AddCircleOutline to stringResource(R.string.changelog_added)
                    "Changed" -> Icons.Outlined.Autorenew to stringResource(R.string.changelog_changed)
                    "Fixed" -> Icons.Outlined.Build to stringResource(R.string.changelog_fixed)
                    else -> Icons.Outlined.Autorenew to title
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                ) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(label, style = MaterialTheme.typography.titleSmall)
                }
            }
            section.items.forEach { item ->
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Surface(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        shape = CircleShape,
                        modifier = Modifier.padding(top = 7.dp).size(5.dp),
                    ) {}
                    Text(item, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun localDate(iso: String): String = runCatching {
    LocalDate.parse(iso).format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
}.getOrDefault(iso)
