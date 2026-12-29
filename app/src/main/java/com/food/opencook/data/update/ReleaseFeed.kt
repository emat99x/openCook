/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.update

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.longOrNull

data class Release(val versionName: String, val apkUrl: String, val size: Long)

/** Picks the update out of GitHub's list of releases. */
object ReleaseFeed {

    /**
     * The newest release with an APK that is newer than [current], or null. An older version
     * is never offered. Pre-releases count only with [preReleases].
     */
    fun newer(listJson: String, current: String, preReleases: Boolean): Release? {
        val installed = AppVersion.parse(current) ?: return null
        val list = Json.parseToJsonElement(listJson) as? JsonArray ?: return null
        return list.filterIsInstance<JsonObject>()
            .filterNot { it.flag("draft") || (!preReleases && it.flag("prerelease")) }
            .mapNotNull { release ->
                val name = release.text("tag_name") ?: return@mapNotNull null
                val version = AppVersion.parse(name) ?: return@mapNotNull null
                val apk = (release["assets"] as? JsonArray)?.filterIsInstance<JsonObject>()
                    ?.firstOrNull { it.text("name")?.endsWith(".apk") == true }
                    ?: return@mapNotNull null
                val url = apk.text("browser_download_url")?.takeIf { it.startsWith("https://") }
                    ?: return@mapNotNull null
                val size = (apk["size"] as? JsonPrimitive)?.longOrNull ?: return@mapNotNull null
                version to Release(name, url, size)
            }
            .filter { it.first > installed }
            .maxByOrNull { it.first }
            ?.second
    }

    private fun JsonObject.text(key: String) = (this[key] as? JsonPrimitive)?.contentOrNull
    private fun JsonObject.flag(key: String) = (this[key] as? JsonPrimitive)?.booleanOrNull == true
}
