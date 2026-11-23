package com.anangkur.movieku.utils

import android.graphics.Bitmap
import coil.size.Size
import coil.transform.Transformation

/**
 * Coil 2 no longer bundles `coil.transform.BlurTransformation`, so the backdrop blur is done
 * here: downscale, box-blur, upscale. Cheap, RenderScript-free, and runs on Coil's worker thread.
 */
class BlurTransformation(private val sampleSize: Int = 8, private val radius: Int = 2) : Transformation {

    override val cacheKey: String = "blur-$sampleSize-$radius"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        val smallWidth = (input.width / sampleSize).coerceAtLeast(1)
        val smallHeight = (input.height / sampleSize).coerceAtLeast(1)
        val small = Bitmap.createScaledBitmap(input, smallWidth, smallHeight, true)
        val blurred = boxBlur(small, radius)
        return Bitmap.createScaledBitmap(blurred, input.width, input.height, true)
    }

    private fun boxBlur(src: Bitmap, radius: Int): Bitmap {
        val width = src.width
        val height = src.height
        val inPixels = IntArray(width * height)
        src.getPixels(inPixels, 0, width, 0, 0, width, height)
        val outPixels = IntArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                var alpha = 0
                var red = 0
                var green = 0
                var blue = 0
                var count = 0
                for (dy in -radius..radius) {
                    val yy = (y + dy).coerceIn(0, height - 1)
                    for (dx in -radius..radius) {
                        val xx = (x + dx).coerceIn(0, width - 1)
                        val pixel = inPixels[yy * width + xx]
                        alpha += pixel ushr 24
                        red += (pixel shr 16) and 0xff
                        green += (pixel shr 8) and 0xff
                        blue += pixel and 0xff
                        count++
                    }
                }
                outPixels[y * width + x] = ((alpha / count) shl 24) or
                        ((red / count) shl 16) or ((green / count) shl 8) or (blue / count)
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(outPixels, 0, width, 0, 0, width, height)
        }
    }
}
