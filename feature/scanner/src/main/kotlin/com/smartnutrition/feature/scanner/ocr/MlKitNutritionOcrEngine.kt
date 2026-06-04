package com.smartnutrition.feature.scanner.ocr

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await

/**
 * ML Kit Latin + Korean OCR. 한·영 영양표를 모두 인식합니다.
 */
class MlKitNutritionOcrEngine : NutritionOcrEngine {

    private val latinClient by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    private val koreanClient by lazy {
        TextRecognition.getClient(
            KoreanTextRecognizerOptions.Builder().build(),
        )
    }

    override suspend fun recognizeText(bitmap: Bitmap): String = coroutineScope {
        val prepared = OcrImagePreprocessor.prepare(bitmap)
        val shouldRecyclePrepared = prepared !== bitmap
        try {
            val image = InputImage.fromBitmap(prepared, 0)
            val latinDeferred = async { latinClient.process(image).await() }
            val koreanDeferred = async { koreanClient.process(image).await() }
            OcrReadingOrder.merge(latinDeferred.await(), koreanDeferred.await())
        } finally {
            if (shouldRecyclePrepared && !prepared.isRecycled) {
                prepared.recycle()
            }
        }
    }
}

internal object OcrReadingOrder {

    fun merge(vararg results: Text): String {
        val rows = mutableListOf<RowLine>()
        for (result in results) {
            for (block in result.textBlocks) {
                for (line in block.lines) {
                    val box = line.boundingBox ?: continue
                    val trimmed = line.text.trim()
                    if (trimmed.isNotEmpty()) {
                        rows += RowLine(box, trimmed)
                    }
                }
            }
        }
        if (rows.isEmpty()) {
            return results.firstOrNull { it.text.isNotBlank() }?.text.orEmpty()
        }

        val rowTolerance = medianLineHeight(rows).coerceAtLeast(12) / 2
        return rows
            .sortedWith(
                compareBy<RowLine> { it.box.centerY() / rowTolerance }
                    .thenBy { it.box.left },
            )
            .map { it.text }
            .distinct()
            .joinToString("\n")
    }

    private fun medianLineHeight(rows: List<RowLine>): Int {
        if (rows.isEmpty()) return 24
        val heights = rows.map { it.box.height() }.sorted()
        return heights[heights.size / 2]
    }

    private data class RowLine(val box: Rect, val text: String)
}
