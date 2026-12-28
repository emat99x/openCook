/*
 *  openCook fork. Licensed under the GNU General Public License v3 or later.
 */

package com.food.opencook.data.export

import java.io.ByteArrayOutputStream
import java.net.URI
import java.util.Locale

/**
 * Android's PdfDocument cannot create links, so they are appended to the finished file as a
 * PDF "incremental update". Understands the plain layout Android (Skia) writes; on anything
 * else the file is returned unchanged.
 */
object PdfLinks {

    /** A clickable rectangle on page [page] (from 0), measured from the top left in points. */
    data class Area(val page: Int, val left: Float, val top: Float, val right: Float, val bottom: Float)

    fun add(pdf: ByteArray, url: String, areas: List<Area>, pageHeight: Int): ByteArray =
        runCatching { append(pdf, url, areas, pageHeight) }.getOrDefault(pdf)

    private fun append(pdf: ByteArray, url: String, areas: List<Area>, pageHeight: Int): ByteArray {
        if (areas.isEmpty()) return pdf
        // One char per byte, so positions in the string are positions in the file.
        val text = String(pdf, Charsets.ISO_8859_1)

        val start = Regex("""startxref\s+(\d+)""").findAll(text).last().groupValues[1].toInt()
        val trailer = text.substring(text.indexOf("trailer", start))
        val size = Regex("""/Size (\d+)""").find(trailer)!!.groupValues[1].toInt()
        val root = Regex("""/Root (\d+) 0 R""").find(trailer)!!.groupValues[1].toInt()
        val info = Regex("""/Info (\d+) 0 R""").find(trailer)?.groupValues?.get(1)

        fun dictionary(id: Int): String {
            val header = Regex("""(?<![0-9])$id 0 obj\s+""").find(text)!!
            val from = header.range.last + 1
            return text.substring(from, text.indexOf("endobj", from)).trimEnd()
        }

        fun pagesBelow(id: Int): List<Int> {
            val dictionary = dictionary(id)
            val kids = Regex("""/Kids \[([^\]]*)]""").find(dictionary) ?: return listOf(id)
            return Regex("""(\d+) 0 R""").findAll(kids.groupValues[1])
                .flatMap { pagesBelow(it.groupValues[1].toInt()) }
                .toList()
        }

        val tree = Regex("""/Pages (\d+) 0 R""").find(dictionary(root))!!.groupValues[1].toInt()
        val pages = pagesBelow(tree)

        val address = URI(url).toASCIIString()
            .replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)")

        val out = ByteArrayOutputStream()
        out.write(pdf)
        if (!text.endsWith("\n")) out.write('\n'.code)
        val offsets = sortedMapOf<Int, Int>()
        fun write(id: Int, body: String) {
            offsets[id] = out.size()
            out.write("$id 0 obj\n$body\nendobj\n".toByteArray(Charsets.ISO_8859_1))
        }

        var next = size
        for ((page, onPage) in areas.groupBy { it.page }) {
            val id = pages[page]
            val old = dictionary(id)
            require(old.endsWith(">>") && "/Annots" !in old)
            val references = onPage.map { area ->
                val rect = listOf(area.left, pageHeight - area.bottom, area.right, pageHeight - area.top)
                    .joinToString(" ") { String.format(Locale.US, "%.2f", it) }
                val annotation = next++
                write(
                    annotation,
                    "<</Type /Annot\n/Subtype /Link\n/Rect [$rect]\n/Border [0 0 0]\n/F 4\n" +
                        "/A <</Type /Action\n/S /URI\n/URI ($address)>>>>",
                )
                "$annotation 0 R"
            }
            write(id, old.dropLast(2) + "\n/Annots [" + references.joinToString(" ") + "]>>")
        }

        val xref = out.size()
        val table = buildString {
            append("xref\n0 1\n0000000000 65535 f \n")
            offsets.forEach { (id, offset) ->
                append("$id 1\n").append(String.format(Locale.US, "%010d 00000 n \n", offset))
            }
            append("trailer\n<</Size $next\n/Root $root 0 R\n")
            if (info != null) append("/Info $info 0 R\n")
            append("/Prev $start>>\nstartxref\n$xref\n%%EOF\n")
        }
        out.write(table.toByteArray(Charsets.ISO_8859_1))
        return out.toByteArray()
    }
}
