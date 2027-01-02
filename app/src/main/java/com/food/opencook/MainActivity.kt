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

package com.food.opencook

import com.food.opencook.ui.theme.AccentStore
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.food.opencook.share.ForkImportActivity
import com.food.opencook.share.ShareImportBus
import com.food.opencook.ui.OpenCookApp
import com.food.opencook.ui.ThemeViewModel
import com.food.opencook.ui.theme.OpenCookTheme
import com.food.opencook.ui.theme.ThemeModeStore
import com.food.opencook.widget.ForkWidgetOpen
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var shareImportBus: ShareImportBus

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleShareIntent(intent)
        openFromWidget(intent)
        setContent {
            val themeViewModel: ThemeViewModel = hiltViewModel()
            val dynamicColor by themeViewModel.dynamicColor.collectAsStateWithLifecycle()
            val fontScale by themeViewModel.fontScale.collectAsStateWithLifecycle()
            val darkTheme = ThemeModeStore.mode(this).isDark()
            // The status and navigation bar icons follow the app's theme, not only the system's.
            LaunchedEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(
                        Color.argb(0xe6, 0xff, 0xff, 0xff),
                        Color.argb(0x80, 0x1b, 0x1b, 0x1b),
                    ) { darkTheme },
                )
            }
            OpenCookTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, fontScale = fontScale, accent = AccentStore.accent(this)) {
                OpenCookApp()
            }
        }
    }

    // singleTop: a fresh share while we're already running arrives here, not via onCreate.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleShareIntent(intent)
        openFromWidget(intent)
    }

    // openCook fork: a tap on the widget's title shows the shopping list.
    private fun openFromWidget(intent: Intent?) {
        if (intent?.getBooleanExtra(ForkWidgetOpen.EXTRA, false) != true) return
        intent.removeExtra(ForkWidgetOpen.EXTRA)
        ForkWidgetOpen.shopping.value = true
    }

    /** Pull the recipe URL out of a "share text" intent and hand it to the import flow. */
    private fun handleShareIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_SEND || intent.type != "text/plain") return
        // openCook fork: some apps share a Markdown or JSON file as plain text.
        if (intent.hasExtra(Intent.EXTRA_STREAM)) {
            startActivity(
                Intent(intent).setClass(this, ForkImportActivity::class.java)
                    .setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            )
            intent.removeExtra(Intent.EXTRA_STREAM)
            return
        }
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        // EXTRA_TEXT may be "Title https://…" — take the first http(s) URL.
        val url = Regex("""https?://\S+""").find(text)?.value ?: return
        shareImportBus.submit(url)
    }
}
