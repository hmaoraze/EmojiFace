package top.maary.emojiface.util

import java.io.DataOutputStream
import java.io.OutputStream
import java.nio.ByteBuffer
import java.util.zip.CRC32
import java.util.zip.Deflater
import java.util.zip.DeflaterOutputStream

/** Lossless 8-bit sRGB photos. Memory use is bounded by one scanline and a compression buffer. */
internal fun writeRgbPng(
    output: OutputStream,
    width: Int,
    height: Int,
    readRow: (y: Int, pixels: IntArray) -> Unit
) {
    val stream = DataOutputStream(output)
    stream.write(byteArrayOf(0x89.toByte(), 80, 78, 71, 13, 10, 26, 10))
    val header = ByteBuffer.allocate(13).putInt(width).putInt(height)
        .put(8).put(2).put(0).put(0).put(0)
    stream.writeChunk("IHDR", header.array())
    stream.writeChunk("sRGB", byteArrayOf(0))

    val imageData = object : OutputStream() {
        override fun write(value: Int) = write(byteArrayOf(value.toByte()))
        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            stream.writeChunk("IDAT", bytes, offset, length)
        }
    }
    val deflater = Deflater(Deflater.BEST_SPEED)
    try {
        val compressed = DeflaterOutputStream(imageData, deflater, 64 * 1024)
        val pixels = IntArray(width)
        val row = ByteArray(1 + 3 * width)
        row[0] = 1 // PNG Sub filter: each channel is relative to the pixel on its left.
        for (y in 0 until height) {
            readRow(y, pixels)
            var left = 0
            var offset = 1
            for (pixel in pixels) {
                row[offset++] = ((pixel ushr 16) - (left ushr 16)).toByte()
                row[offset++] = ((pixel ushr 8) - (left ushr 8)).toByte()
                row[offset++] = (pixel - left).toByte()
                left = pixel
            }
            compressed.write(row)
        }
        compressed.finish()
    } finally {
        deflater.end()
    }
    stream.writeChunk("IEND", byteArrayOf())
}

private fun DataOutputStream.writeChunk(
    type: String,
    data: ByteArray,
    offset: Int = 0,
    length: Int = data.size
) {
    val name = type.toByteArray(Charsets.US_ASCII)
    writeInt(length)
    write(name)
    write(data, offset, length)
    val crc = CRC32()
    crc.update(name)
    crc.update(data, offset, length)
    writeInt(crc.value.toInt())
}
