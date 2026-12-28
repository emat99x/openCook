/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.export

import com.food.opencook.data.backup.BackupCounts
import com.food.opencook.data.backup.BackupFormat
import com.food.opencook.data.backup.BackupManifest
import com.food.opencook.data.backup.RecipeDtoEncoder
import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.data.remote.dto.RecipeDto
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * A ZIP in the backup format holding only the given recipes and their photos (no shopping
 * list, pantry or meal plan). It can be restored like a backup or imported as a recipe file.
 */
object RecipeArchive {

    fun write(
        out: OutputStream,
        recipes: List<RecipeWithDetails>,
        json: Json,
        appVersionName: String,
        householdName: String?,
    ) {
        val photos = LinkedHashMap<String, File>()
        for (details in recipes) {
            details.images.sortedByDescending { it.isPrimary }
                .firstNotNullOfOrNull { img -> img.localPath?.let(::File)?.takeIf { it.exists() && it.length() > 0 } }
                ?.let { photos[details.recipe.id] = it }
        }
        val dtos = recipes.map { details ->
            val id = details.recipe.id
            RecipeDtoEncoder.encode(details, if (id in photos) BackupFormat.imageEntry(id) else null)
        }
        val createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date())
        val manifest = BackupManifest(
            createdAt = createdAt,
            appVersionName = appVersionName,
            householdName = householdName,
            counts = BackupCounts(recipes = recipes.size, images = photos.size),
        )

        ZipOutputStream(out.buffered()).use { zip ->
            fun entry(name: String, bytes: ByteArray) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
            entry(BackupFormat.RECIPES, json.encodeToString(ListSerializer(RecipeDto.serializer()), dtos).encodeToByteArray())
            photos.forEach { (id, file) -> entry(BackupFormat.imageEntry(id), file.readBytes()) }
            entry(BackupFormat.MANIFEST, json.encodeToString(BackupManifest.serializer(), manifest).encodeToByteArray())
        }
    }
}
