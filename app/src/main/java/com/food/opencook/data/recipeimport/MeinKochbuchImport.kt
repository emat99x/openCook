/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.recipeimport

import com.food.opencook.util.Quantities
import com.food.opencook.data.remote.dto.HowToStepDto
import com.food.opencook.data.remote.dto.IngredientDto
import com.food.opencook.data.remote.dto.RecipeDto
import com.food.opencook.util.RecipeCategories
import com.food.opencook.util.SourceLink
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.ByteArrayOutputStream
import java.util.Base64
import java.util.UUID
import java.util.zip.GZIPInputStream
import kotlin.math.roundToInt

/**
 * Reads the files of the app "Mein Kochbuch" (T. Schwarz): a backup (.bckp) and a single
 * recipe (.rcp). Both are gzip-compressed JSON; a backup has `recipes` and `folders` objects
 * keyed by id, a single recipe file is one recipe object without the folder names.
 *
 * Not taken over because openCook has no place for them: photos of single steps, the old
 * meal plan (`schedule`) and the shopping list.
 */
object MeinKochbuchImport {

    private const val GROUP = "|%group%|"
    private const val MAX_BYTES = 200L * 1024 * 1024

    fun isGzip(bytes: ByteArray): Boolean =
        bytes.size > 2 && bytes[0] == 0x1f.toByte() && bytes[1] == 0x8b.toByte()

    fun read(bytes: ByteArray, json: Json): List<ImportedRecipe> {
        val root = json.parseToJsonElement(unzip(bytes).decodeToString()) as? JsonObject ?: return emptyList()
        val folders = (root["folders"] as? JsonObject).orEmpty()
            .mapNotNull { (id, folder) -> (folder as? JsonObject)?.text("nm")?.let { id to it } }
            .toMap()
        val recipes = when (val all = root["recipes"]) {
            is JsonObject -> all.values.toList()
            is JsonArray -> all
            else -> listOf(root)
        }
        return recipes.mapNotNull { (it as? JsonObject)?.let { recipe -> convert(recipe, folders) } }
    }

    private fun unzip(bytes: ByteArray): ByteArray {
        val out = ByteArrayOutputStream()
        GZIPInputStream(bytes.inputStream()).use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                require(out.size() <= MAX_BYTES) { "File too large" }
            }
        }
        return out.toByteArray()
    }

    private fun convert(recipe: JsonObject, folders: Map<String, String>): ImportedRecipe? {
        val name = recipe.text("nm") ?: return null
        if ("ing" !in recipe && "stps" !in recipe) return null

        var section: String? = null
        val ingredients = mutableListOf<IngredientDto>()
        for (line in recipe.objects("ing")) {
            val amount = line.text("qnt").orEmpty()
            val ingredient = line.text("nm").orEmpty()
            if (amount == GROUP) {
                section = ingredient.ifEmpty { null }
            } else if (amount.isNotEmpty() || ingredient.isNotEmpty()) {
                ingredients += ingredient(amount, ingredient).copy(openCookSection = section)
            }
        }
        val (stepTexts, source) = takeSource(
            recipe.objects("stps").mapNotNull { it.text("txt") },
            SourceLink.normalize(recipe.text("src")),
        )
        val steps = stepTexts
            // An id keeps the importer from splitting a single step into sentences.
            .map { HowToStepDto(text = it, openCookId = UUID.randomUUID().toString()) }

        // "Folders" work like tags there: a recipe can be in several. Only an unambiguous one
        // becomes the collection. `fol` is a leftover from earlier versions of that app and often
        // outdated, so it only counts when the list is empty.
        val listed = (recipe["folders"] as? JsonArray).orEmpty()
            .mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
            .distinct()
            .mapNotNull { folders[it] }
        val folderNames = listed.ifEmpty { listOfNotNull(recipe.text("fol")?.let { folders[it] }) }
        // Several folders: kept as tags, except those already shown as a category.
        val tags = if (folderNames.size > 1) folderNames.filter { categoryOf(it) == null } else emptyList()

        val portions = recipe.text("prs")?.toDoubleOrNull()?.takeIf { it > 0 }
        val unit = recipe.text("prsTp")
            ?.takeUnless { it.equals("Portionen", ignoreCase = true) || it.equals("Portion", ignoreCase = true) }
        // Only the total time exists there; it is taken as the cooking time.
        val minutes = recipe.text("time")?.toDoubleOrNull()?.roundToInt()?.takeIf { it > 0 }

        val image = recipe.text("img")
        val webImage = image?.takeIf { it.startsWith("http") }

        return ImportedRecipe(
            dto = RecipeDto(
                name = name,
                openCookServings = portions?.roundToInt()?.coerceAtLeast(1),
                openCookServingsExact = portions,
                openCookServingsUnit = unit,
                openCookCategory = RecipeCategories.toStored(folderNames.mapNotNull(::categoryOf)),
                openCookIngredients = ingredients,
                recipeInstructions = steps,
                openCookTags = tags,
                cookTime = minutes?.let { "PT${it}M" },
                cookbook = folderNames.singleOrNull(),
                url = source?.takeIf { SourceLink.isWebUrl(it) },
                openCookSource = source?.takeUnless { SourceLink.isWebUrl(it) },
            ),
            imageBytes = image?.takeIf { webImage == null }
                ?.let { runCatching { Base64.getMimeDecoder().decode(it) }.getOrNull() },
            imageUrl = webImage,
        )
    }

    /**
     * A source written into the steps as "Quelle: …" moves to the recipe's source field and is
     * cut from the step. If the recipe already names another source, the step stays as it is.
     */
    private fun takeSource(steps: List<String>, known: String?): Pair<List<String>, String?> {
        var source = known
        val cleaned = steps.mapNotNull { step ->
            SOURCE_LINE.replace(step) { match ->
                val bracketed = match.groupValues[1].isNotEmpty()
                var value = match.groupValues[2].trim()
                if (bracketed) value = value.removeSuffix(".").removeSuffix(")")
                val found = SourceLink.normalize(value.trim().trimEnd('.', ',', ';'))
                if (found != null && (source == null || source == found)) {
                    source = found
                    ""
                } else {
                    match.value
                }
            }.trim().ifEmpty { null }
        }
        return cleaned to source
    }

    private val SOURCE_LINE = Regex("""(\()?\bQuelle[ \t]*:\s*([^\n]+)""", RegexOption.IGNORE_CASE)

    private fun categoryOf(folder: String): String? = when (folder.lowercase()) {
        "suppen" -> "soup"
        "salate" -> "salad"
        "pastagerichte" -> "pasta"
        "desserts" -> "dessert"
        else -> RecipeCategories.matchKeyOrNull(folder)
    }

    private val AMOUNT = Regex("""^(\d+\s+\d+/\d+|\d+\s*/\s*\d+|\d+\s*[½¼¾⅓⅔]|[½¼¾⅓⅔]|\d+(?:[.,]\d+)?)(.*)$""")
    // openCook fork: "1-2 EL", "2 bis 3".
    private val AMOUNT_RANGE = Regex("""^(\d+(?:[.,]\d+)?)\s*(?:[-–]|bis)\s*(\d+(?:[.,]\d+)?)(\s*\D.*)?$""")
    private val FRACTIONS = mapOf('½' to 0.5, '¼' to 0.25, '¾' to 0.75, '⅓' to 1.0 / 3, '⅔' to 2.0 / 3)

    /**
     * Splits the free-text amount ("500 g", "1/4 l", "½ TL") into number and unit, so it can be
     * scaled. Words ("etwas") are kept as text with the name.
     */
    internal fun ingredient(amount: String, name: String): IngredientDto {
        if (amount.isEmpty()) return IngredientDto(name = name)
        if (name.isEmpty()) return IngredientDto(name = amount)
        AMOUNT_RANGE.find(amount)?.let { range ->
            val (a, b, rest) = range.destructured
            val q = Quantities.of(a.replace(',', '.').toDouble(), b.replace(',', '.').toDouble())
            return IngredientDto(q.low, rest.trim().ifEmpty { null }, name, openCookQuantityMax = q.high)
        }
        val match = AMOUNT.find(amount)
        if (match != null) {
            val rest = match.groupValues[2].trim()
            val isRange = rest.firstOrNull()?.let { it.isDigit() || it in "-–—/.,x×" } == true ||
                rest.startsWith("bis ")
            val number = if (isRange) null else number(match.groupValues[1])
            if (number != null) {
                return IngredientDto(quantity = number, unit = rest.ifEmpty { null }, name = name)
            }
        }
        return IngredientDto(name = if (amount.first().isLetter()) "$name ($amount)" else "$amount $name")
    }

    private fun number(text: String): Double? {
        val fraction = FRACTIONS[text.last()]
        if (fraction != null) {
            return (text.dropLast(1).trim().toDoubleOrNull() ?: 0.0) + fraction
        }
        if ('/' !in text) return text.replace(',', '.').toDoubleOrNull()
        val (top, bottom) = text.split('/').map { it.trim() }
        val whole = top.substringBeforeLast(' ', "").trim().toDoubleOrNull() ?: 0.0
        val above = top.substringAfterLast(' ').toDoubleOrNull() ?: return null
        val below = bottom.toDoubleOrNull()?.takeIf { it > 0 } ?: return null
        return whole + above / below
    }

    private fun JsonObject.text(key: String): String? =
        (this[key]?.takeUnless { it is JsonNull } as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

    private fun JsonObject.objects(key: String): List<JsonObject> =
        (this[key] as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }

    private fun JsonObject?.orEmpty(): Map<String, JsonElement> = this ?: emptyMap()
}
