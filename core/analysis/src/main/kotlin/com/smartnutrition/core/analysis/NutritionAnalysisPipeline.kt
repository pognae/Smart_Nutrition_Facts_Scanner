package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.AppLanguage
import com.smartnutrition.core.model.ScanResult

/**
 * 파서 + 건강 점수를 한 번에 실행하는 순수 Kotlin 파이프라인.
 */
class NutritionAnalysisPipeline(
    private val parser: NutritionLabelParser = NutritionLabelParser(),
    private val calculator: HealthScoreCalculator = HealthScoreCalculator(),
) {

    fun analyze(ocrText: String, language: AppLanguage = AppLanguage.Korean): ScanResult {
        val (nutrients, confidence) = parser.parse(ocrText)
        val health = calculator.calculate(nutrients, language)
        return ScanResult(
            nutrients = nutrients,
            health = health,
            ocrText = ocrText,
            parseConfidence = confidence,
        )
    }
}
