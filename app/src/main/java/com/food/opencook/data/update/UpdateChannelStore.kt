/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

import android.content.Context

/** Which releases the update check looks at. Stable unless switched. Kept per device. */
object UpdateChannelStore {
    private const val FILE = "fork_update"
    private const val PRE_RELEASES = "pre_releases"

    fun preReleases(context: Context): Boolean =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(PRE_RELEASES, false)

    fun setPreReleases(context: Context, enabled: Boolean) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(PRE_RELEASES, enabled).apply()
    }
}
