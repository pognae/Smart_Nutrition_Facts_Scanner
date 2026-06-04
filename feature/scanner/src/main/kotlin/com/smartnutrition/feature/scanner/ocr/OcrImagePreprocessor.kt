package com.smartnutrition.feature.scanner.ocr

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * ML Kit OCR 정확도를 높이기 위한 이미지 전처리.
 */
internal object OcrImagePreprocessor {

    private const val TARGET_MIN_WIDTH = 1280
    private const val MAX_DIMENSION = 2048

    fun prepare(source: Bitmap): Bitmap {
        val scaled = scaleForOcr(source)
        val enhanced = enhanceContrast(scaled)
        if (scaled !== source && scaled !== enhanced && !scaled.isRecycled) {
            scaled.recycle()
        }
        return enhanced
    }

    private fun scaleForOcr(source: Bitmap): Bitmap {
        val width = source.width
        val height = source.height
        val maxDim = max(width, height)

        val scale = when {
            width < TARGET_MIN_WIDTH -> TARGET_MIN_WIDTH.toFloat() / width
            maxDim > MAX_DIMENSION -> MAX_DIMENSION.toFloat() / maxDim
            else -> return source
        }

        val newWidth = (width * scale).roundToInt().coerceAtLeast(1)
        val newHeight = (height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(source, newWidth, newHeight, true)
    }

    private fun enhanceContrast(source: Bitmap): Bitmap {
        val output = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        val contrast = 1.25f
        val brightness = 8f
        val scale = contrast
        val translate = (-.5f * scale + .5f) * 255f + brightness

        val matrix = ColorMatrix(
            floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        paint.colorFilter = ColorMatrixColorFilter(matrix)
        canvas.drawBitmap(source, 0f, 0f, paint)

        if (output !== source && source !== output) {
            // scaled bitmap from createScaledBitmap should be recycled by caller path if needed
        }
        return output
    }
}
