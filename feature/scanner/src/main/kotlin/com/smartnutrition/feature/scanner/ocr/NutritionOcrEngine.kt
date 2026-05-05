package com.smartnutrition.feature.scanner.ocr

import android.graphics.Bitmap

/**
 * 비전 OCR 추상화 — 다른 앱에서 ML Kit 대체 구현으로 교체 가능.
 */
fun interface NutritionOcrEngine {
    suspend fun recognizeText(bitmap: Bitmap): String
}
