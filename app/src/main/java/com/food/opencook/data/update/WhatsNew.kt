/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

import android.content.Context

/** Remembers for which version the list of changes was last dealt with. Device-local. */
object WhatsNew {
    private fun prefs(context: Context) = context.getSharedPreferences("fork_whats_new", Context.MODE_PRIVATE)

    /** Show after an update only: not on a fresh install, not twice for a version. */
    fun due(seen: String?, current: String, updatedInstall: Boolean): Boolean =
        seen != current && (seen != null || updatedInstall)

    fun enabled(context: Context): Boolean = prefs(context).getBoolean("enabled", true)
    fun setEnabled(context: Context, enabled: Boolean) = prefs(context).edit().putBoolean("enabled", enabled).apply()

    fun due(context: Context, current: String): Boolean {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        val due = due(prefs(context).getString("seen", null), current, info.firstInstallTime != info.lastUpdateTime)
        if (!due || !enabled(context)) seen(context, current)
        return due && enabled(context)
    }

    fun seen(context: Context, current: String) = prefs(context).edit().putString("seen", current).apply()
}
