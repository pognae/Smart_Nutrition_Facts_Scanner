package com.smartnutrition.feature.scanner.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.korean.KoreanTextRecognizerOptions
import kotlinx.coroutines.tasks.await

/**
 * ML Kit 한국어 텍스트 인식. 온디바이스 “AI” OCR.
 */
class MlKitNutritionOcrEngine : NutritionOcrEngine {

    private val client by lazy {
        TextRecognition.getClient(
            KoreanTextRecognizerOptions.Builder().build(),
        )
    }

    override suspend fun recognizeText(bitmap: Bitmap): String {
        val image = InputImage.fromBitmap(bitmap, 0)
        val result = client.process(image).await()
        return result.text
    }
}
