/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.recipeimport

import com.food.opencook.BuildConfig
import com.food.opencook.data.update.AppVersion

/**
 * [fileVersion] if it is newer than this app, else null. Such a file may hold fields this
 * version does not know, which are left out on import.
 */
fun newerThanApp(fileVersion: String?, appVersion: String = BuildConfig.VERSION_NAME): String? {
    val file = fileVersion?.let(AppVersion::parse) ?: return null
    val own = AppVersion.parse(appVersion) ?: return null
    return fileVersion.takeIf { file > own }
}
