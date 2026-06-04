package com.smartnutrition.core.model

/**
 * 스캔·분석 파이프라인의 최종 결과.
 */
data class ScanResult(
    val nutrients: NutrientValues,
    val health: HealthScore,
    val ocrText: String,
    val parseConfidence: ParseConfidence,
) {
    val isNutritionLabelFound: Boolean
        get() = with(nutrients) {
            caloriesKcal != null || sugarG != null || sodiumMg != null
        }
}

enum class ParseConfidence {
    High,
    Partial,
    Low,
}
