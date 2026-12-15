package top.maary.emojiface.facedetection

import ai.onnxruntime.OnnxJavaType
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import top.maary.emojiface.R
import java.io.Closeable
import java.nio.ByteBuffer
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YoloPoseDetector @Inject constructor(
    @ApplicationContext context: Context
) : Closeable {

    private val ortEnv: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session = context.resources.openRawResource(R.raw.face).use { model ->
        ortEnv.createSession(model.readBytes())
    }

    // The graph accepts HWC BGR pixels directly. Keep only a strip of ARGB pixels on the heap.
    fun detect(bitmap: Bitmap): DetectionResult {
        val width = bitmap.width
        val height = bitmap.height
        val input = ByteBuffer.allocateDirect(width * height * 3)
        val rows = minOf(32, height)
        val pixels = IntArray(width * rows)
        val bgr = ByteArray(pixels.size * 3)
        for (y in 0 until height step rows) {
            val count = minOf(rows, height - y)
            bitmap.getPixels(pixels, 0, width, 0, y, width, count)
            var offset = 0
            for (i in 0 until width * count) {
                val pixel = pixels[i]
                bgr[offset++] = pixel.toByte()
                bgr[offset++] = (pixel ushr 8).toByte()
                bgr[offset++] = (pixel ushr 16).toByte()
            }
            input.put(bgr, 0, offset)
        }
        input.flip()
        val shape = longArrayOf(height.toLong(), width.toLong(), 3)
        OnnxTensor.createTensor(ortEnv, input, shape, OnnxJavaType.UINT8).use { tensor ->
            session.run(mapOf("bgr" to tensor)).use { results ->
                @Suppress("UNCHECKED_CAST")
                return DetectionResult(results[0].value as Array<FloatArray>)
            }
        }
    }

    override fun close() = session.close()
}
