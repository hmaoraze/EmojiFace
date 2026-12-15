package top.maary.emojiface.util

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.util.zip.CRC32
import java.util.zip.InflaterInputStream
import kotlin.random.Random

class RgbPngWriterTest {
    @Test
    fun roundTripsSinglePixelAndMultipleDataChunks() {
        val random = Random(42)
        for ((width, height) in listOf(1 to 1, 549 to 343)) {
            val pixels = IntArray(width * height) { random.nextInt() or 0xff000000.toInt() }
            val bytes = ByteArrayOutputStream()
            writeRgbPng(bytes, width, height) { y, row ->
                pixels.copyInto(row, startIndex = y * width, endIndex = (y + 1) * width)
            }
            val png = DataInputStream(bytes.toByteArray().inputStream())
            assertEquals(0x89504e470d0a1a0aUL.toLong(), png.readLong())
            val compressed = ByteArrayOutputStream()
            while (png.available() > 0) {
                val length = png.readInt()
                val type = ByteArray(4).also { png.readFully(it) }
                val data = ByteArray(length).also { png.readFully(it) }
                val crc = CRC32().apply { update(type); update(data) }
                assertEquals(crc.value.toInt(), png.readInt())
                if (type.decodeToString() == "IDAT") compressed.write(data)
            }
            val scanlines = InflaterInputStream(compressed.toByteArray().inputStream())
            val decoded = IntArray(pixels.size)
            for (y in 0 until height) {
                assertEquals(1, scanlines.read())
                val channels = IntArray(3)
                for (x in 0 until width) {
                    for (i in channels.indices) {
                        channels[i] = (channels[i] + scanlines.read()) and 255
                    }
                    decoded[y * width + x] = (255 shl 24) or (channels[0] shl 16) or
                        (channels[1] shl 8) or channels[2]
                }
            }
            assertEquals(-1, scanlines.read())
            scanlines.close()
            assertArrayEquals(pixels, decoded)
        }
    }
}
