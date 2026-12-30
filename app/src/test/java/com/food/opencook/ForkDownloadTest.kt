/*
 * openCook (modified fork, github.com/ematlabs/openCook). Licensed under the GNU GPL v3 or later.
 */

package com.food.opencook

import com.food.opencook.data.update.ResumableDownload
import com.food.opencook.util.RecipeCategories
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.net.InetSocketAddress

class ForkDownloadTest {
    private val data = ByteArray(300_000) { (it % 251).toByte() }
    private val ranges = mutableListOf<String?>()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        createContext("/apk") { exchange ->
            val range = exchange.requestHeaders.getFirst("Range")
            ranges += range
            val from = range?.removePrefix("bytes=")?.removeSuffix("-")?.toInt() ?: 0
            exchange.sendResponseHeaders(if (range == null) 200 else 206, (data.size - from).toLong())
            // Every connection breaks after 100 000 bytes.
            runCatching {
                exchange.responseBody.write(data, from, minOf(100_000, data.size - from))
                exchange.responseBody.flush()
                exchange.close()
            }
        }
        start()
    }

    @After
    fun stop() = server.stop(0)

    @Test
    fun aBrokenConnectionIsContinuedWhereItStopped() {
        val file = File.createTempFile("update", ".apk").apply { delete() }
        ResumableDownload.run(
            "http://127.0.0.1:${server.address.port}/apk",
            file,
            data.size.toLong(),
            pause = {},
        )
        assertArrayEquals(data, file.readBytes())
        assertTrue(ranges.size >= 3)
        assertEquals("bytes=100000-", ranges[1])
        file.delete()
    }

    @Test
    fun doughIsACategory() {
        assertEquals("dough", RecipeCategories.matchKeyOrNull("Teig"))
        assertEquals("dessert\ndough", RecipeCategories.toStored(listOf("dough", "dessert")))
    }
}
