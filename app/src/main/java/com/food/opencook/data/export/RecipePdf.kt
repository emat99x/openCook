/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.export

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.StaticLayout
import android.text.TextPaint
import com.food.opencook.data.local.entity.headingAt
import com.food.opencook.data.local.relation.RecipeWithDetails
import com.food.opencook.util.DurationFormat
import com.food.opencook.util.OvenText
import com.food.opencook.util.Portions
import com.food.opencook.util.Quantities
import com.food.opencook.util.ServingsUnit
import com.food.opencook.util.SourceLink
import com.food.opencook.util.portions
import java.io.ByteArrayOutputStream
import java.io.File

/**
 * A4 print layout: title, details and ingredients in a left column, the dish photo to the
 * right of them (scaled to fit, never distorted), then steps, nutrition and notes across the
 * whole width. Without a photo the left column uses the whole width.
 */
object RecipePdf {

    // A4 in PostScript points.
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 42f
    private const val CONTENT_WIDTH = PAGE_WIDTH - 2 * MARGIN
    // 7 cm wide, 10 cm high at most.
    private const val IMAGE_MAX_WIDTH = 7f * 72f / 2.54f
    private const val IMAGE_MAX_HEIGHT = 10f * 72f / 2.54f
    private const val COLUMN_GAP = 14f
    private const val GUTTER = 18f
    private const val INDENT = 16f

    private val titleStyle = style(20f, bold = true)
    private val headingStyle = style(13f, bold = true)
    private val subheadingStyle = style(11f, bold = true)
    private val bodyStyle = style(11f)
    private val italicStyle = style(11f, italic = true)
    private val smallStyle = style(9f, color = Color.DKGRAY)
    private val linkStyle = style(9f, color = Color.rgb(0x1A, 0x57, 0xB0)).apply { isUnderlineText = true }

    private fun style(size: Float, bold: Boolean = false, italic: Boolean = false, color: Int = Color.BLACK) =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = Typeface.create(
                Typeface.SANS_SERIF,
                if (bold) Typeface.BOLD else if (italic) Typeface.ITALIC else Typeface.NORMAL,
            )
        }

    /** One recipe after the other, each from a new page: the dish, then the recipes it uses. */
    fun render(recipes: List<Pair<RecipeWithDetails, File?>>, labels: MarkdownLabels): ByteArray {
        val document = PdfDocument()
        try {
            val pages = Pages(document)
            val links = mutableListOf<Pair<String, List<PdfLinks.Area>>>()
            recipes.forEachIndexed { i, (details, photo) ->
                if (i > 0) pages.newRecipe()
                page(pages, details, labels, photo)?.let(links::add)
            }
            pages.finish()
            val pdf = ByteArrayOutputStream().also(document::writeTo).toByteArray()
            return links.fold(pdf) { file, (url, areas) -> PdfLinks.add(file, url, areas, PAGE_HEIGHT) }
        } finally {
            document.close()
        }
    }

    /** Draws one recipe; returns its web source and where that stands, if it has one. */
    private fun page(pages: Pages, details: RecipeWithDetails, labels: MarkdownLabels, photo: File?): Pair<String, List<PdfLinks.Area>>? {
            val r = details.recipe

            var width = CONTENT_WIDTH
            var imageBottom = 0f
            photo?.let(::decode)?.let { bitmap ->
                // One factor for both sides keeps the proportions.
                val scale = minOf(IMAGE_MAX_WIDTH / bitmap.width, IMAGE_MAX_HEIGHT / bitmap.height)
                val w = bitmap.width * scale
                val h = bitmap.height * scale
                val left = PAGE_WIDTH - MARGIN - w
                pages.canvas.drawBitmap(bitmap, null, RectF(left, MARGIN, left + w, MARGIN + h), Paint(Paint.FILTER_BITMAP_FLAG))
                bitmap.recycle()
                imageBottom = MARGIN + h
                width = CONTENT_WIDTH - w - GUTTER
            }

            // --- left column: title, details, ingredients ---
            pages.text(r.name?.takeIf { it.isNotBlank() } ?: "—", titleStyle, width)
            r.description?.takeIf { it.isNotBlank() }?.let { pages.text(it.trim(), italicStyle, width, before = 6f) }

            val ingredients = details.ingredients.sortedBy { it.position }
            val portions = r.portions?.takeIf { it > 0 }
            // The ingredients heading says "for 4 servings", so the details don't repeat it.
            val servings = if (portions != null && ingredients.isNotEmpty()) null
            else ServingsUnit.describe(r.portions, r.servingsUnit, r.recipeYield, labels.servingsValueTemplate)

            val facts = listOfNotNull(
                r.category?.takeIf { it.isNotBlank() }
                    ?.let { labels.category to it.lines().filter(String::isNotBlank).joinToString(", ") },
                time(r.prepTime)?.let { labels.prep to it },
                time(r.cookTime)?.let { labels.cookLabel(r.ovenTemperature, r.ovenMode) to it },
                time(r.totalTime)?.let { labels.total to it },
                OvenText.format(r.ovenTemperature, labels.ovenModeNames[r.ovenMode])?.let { labels.oven to it },
            )
            pages.gap(8f)
            // Already worded ("4 servings"), so it stands without a label.
            servings?.let { pages.text(it, bodyStyle, width, before = 2f) }
            facts.forEach { (label, value) -> pages.text("$label: $value", bodyStyle, width, before = 2f) }

            if (ingredients.isNotEmpty()) {
                val heading = portions
                    ?.let { ServingsUnit.format(Portions.format(it), r.servingsUnit, labels.servingsValueTemplate) }
                    ?.let { labels.ingredientsForTemplate.format(it) }
                    ?: labels.ingredients
                pages.heading(heading, width)

                // One section per subheading; ingredients before the first one form their own.
                val sections = mutableListOf<MutableList<Pair<String?, String>>>()
                ingredients.forEachIndexed { i, ingredient ->
                    val subheading = ingredients.headingAt(i)
                    if (subheading != null || sections.isEmpty()) sections.add(mutableListOf())
                    val line = listOfNotNull(
                        Quantities.format(ingredient.quantity, ingredient.quantityMax, Portions::format),
                        ingredient.unit?.takeIf { it.isNotBlank() },
                        ingredient.name,
                    ).joinToString(" ")
                    sections.last().add(subheading to line)
                }
                val columnWidth = if (sections.size < 2) width else (width - COLUMN_GAP) / 2
                val blocks = sections.map { section ->
                    section.map { (subheading, line) -> pages.ingredient(subheading, line, columnWidth) }
                }
                val heights = blocks.map { block -> block.sumOf { it.height.toDouble() }.toFloat() }
                pages.columns(
                    IngredientColumns.split(heights).map { column -> column.flatMap { blocks[it] } },
                    columnWidth + COLUMN_GAP,
                )
            }

            // --- full width, below both columns ---
            pages.below(imageBottom)
            val steps = details.instructions.sortedBy { it.position }
            if (steps.isNotEmpty()) {
                pages.heading(labels.instructions, CONTENT_WIDTH)
                steps.forEachIndexed { i, step -> pages.item("${i + 1}.", step.text, CONTENT_WIDTH, before = 5f) }
            }

            details.nutrition?.let { n ->
                val rows = listOfNotNull(
                    n.calories?.let { labels.calories to it },
                    n.proteinContent?.let { labels.protein to it },
                    n.fatContent?.let { labels.fat to it },
                    n.carbohydrateContent?.let { labels.carbs to it },
                    n.fiberContent?.let { labels.fiber to it },
                    n.sugarContent?.let { labels.sugar to it },
                )
                if (rows.isNotEmpty()) {
                    val basis = n.basis?.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                    pages.heading(labels.nutrition + basis, CONTENT_WIDTH)
                    rows.forEach { (label, value) -> pages.text("$label: $value", bodyStyle, CONTENT_WIDTH, before = 2f) }
                }
            }

            r.notes?.takeIf { it.isNotBlank() }?.let {
                pages.heading(labels.notes, CONTENT_WIDTH)
                pages.text(it.trim(), bodyStyle, CONTENT_WIDTH)
            }

            pages.gap(12f)
            r.cookbook?.takeIf { it.isNotBlank() }
                ?.let { pages.text(labels.fromCookbookTemplate.format(it), smallStyle, CONTENT_WIDTH, before = 4f) }
            val areas = mutableListOf<PdfLinks.Area>()
            val source = r.sourceUrl?.takeIf { it.isNotBlank() }
            val link = source?.takeIf { SourceLink.isWebUrl(it) }
            if (link != null) {
                pages.text(labels.sourceTemplate.format("").trim(), smallStyle, CONTENT_WIDTH, before = 4f, keep = 30f)
                pages.text(link, linkStyle, CONTENT_WIDTH, areas = areas)
            } else if (source != null) {
                pages.text(labels.sourceTemplate.format(source), smallStyle, CONTENT_WIDTH, before = 4f)
            }

            return link?.let { it to areas }
    }

    private fun time(iso: String?): String? =
        iso?.let { DurationFormat.toHuman(it) }?.takeIf { it.isNotBlank() }

    private fun decode(file: File): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        // Enough for sharp print (about 300 dpi at the printed size) without a huge file.
        var sample = 1
        while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= 1000) sample *= 2
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }

    /** An ingredient line, with the subheading it must not be separated from. */
    private class Ingredient(val subheading: StaticLayout?, val line: StaticLayout) {
        val subheadingBefore = if (subheading == null) 0f else 8f
        val height = subheadingBefore + (subheading?.height ?: 0) + 2f + line.height
    }

    /** Writes text top to bottom and starts a new page between lines when one is full. */
    private class Pages(private val document: PdfDocument) {
        private var number = 0
        private var page = newPage()
        private var y = MARGIN
        private var firstPage = 1

        val canvas: Canvas get() = page.canvas

        private fun newPage(): PdfDocument.Page =
            document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, ++number).create())

        private fun turn() {
            document.finishPage(page)
            page = newPage()
            y = MARGIN
        }

        fun finish() = document.finishPage(page)

        fun newRecipe() {
            turn()
            firstPage = number
        }

        fun gap(height: Float) {
            y += height
        }

        /** Continue under the photo, which only exists on the first page. */
        fun below(bottom: Float) {
            if (number == firstPage && y < bottom) y = bottom
        }

        fun heading(text: String, width: Float) = text(text, headingStyle, width, before = 16f, keep = 60f)

        fun item(marker: String, text: String, width: Float, before: Float = 2f) {
            y += before
            val layout = layout(text, bodyStyle, width - INDENT)
            if (y + layout.getLineBottom(0) > PAGE_HEIGHT - MARGIN) turn()
            canvas.drawText(marker, MARGIN, y + layout.getLineBaseline(0), bodyStyle)
            lines(layout, MARGIN + INDENT)
        }

        fun ingredient(subheading: String?, line: String, width: Float) = Ingredient(
            subheading?.let { layout(it, subheadingStyle, width) },
            layout(line, bodyStyle, width - INDENT),
        )

        /** Fills the columns side by side, page by page, [step] points apart. */
        fun columns(columns: List<List<Ingredient>>, step: Float) {
            val waiting = columns.map { ArrayDeque(it) }
            while (true) {
                val start = y
                var bottom = y
                waiting.forEachIndexed { i, queue ->
                    y = start
                    val x = MARGIN + i * step
                    while (queue.isNotEmpty()) {
                        val next = queue.first()
                        // On a fresh page it is drawn even if it is taller than the page.
                        if (y + next.height > PAGE_HEIGHT - MARGIN && y > MARGIN) break
                        draw(queue.removeFirst(), x)
                    }
                    bottom = maxOf(bottom, y)
                }
                y = bottom
                if (waiting.all { it.isEmpty() }) return
                turn()
            }
        }

        private fun draw(ingredient: Ingredient, x: Float) {
            ingredient.subheading?.let {
                y += ingredient.subheadingBefore
                lines(it, x)
            }
            y += 2f
            canvas.drawText("•", x, y + ingredient.line.getLineBaseline(0), bodyStyle)
            lines(ingredient.line, x + INDENT)
        }

        /** [keep] is the room that must be left below, so a heading is not stranded. */
        fun text(
            text: String,
            paint: TextPaint,
            width: Float,
            before: Float = 0f,
            keep: Float = 0f,
            areas: MutableList<PdfLinks.Area>? = null,
        ) {
            y += before
            if (keep > 0 && y + keep > PAGE_HEIGHT - MARGIN) turn()
            lines(layout(text, paint, width), MARGIN, areas)
        }

        private fun layout(text: String, paint: TextPaint, width: Float): StaticLayout =
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width.toInt()).build()

        private fun lines(layout: StaticLayout, x: Float, areas: MutableList<PdfLinks.Area>? = null) {
            for (i in 0 until layout.lineCount) {
                val top = layout.getLineTop(i)
                val height = layout.getLineBottom(i) - top
                if (y + height > PAGE_HEIGHT - MARGIN) turn()
                canvas.save()
                canvas.translate(x, y - top)
                canvas.clipRect(0, top, layout.width, top + height)
                layout.draw(canvas)
                canvas.restore()
                // Where this line ended up, so that it can be made clickable.
                areas?.add(PdfLinks.Area(number - 1, x + layout.getLineLeft(i), y, x + layout.getLineRight(i), y + height))
                y += height
            }
        }
    }
}
