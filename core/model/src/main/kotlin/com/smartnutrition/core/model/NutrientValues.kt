package com.smartnutrition.core.model

/**
 * 정규화된 영양 수치(1회 제공량 또는 100g 기준 — [basis] 참고).
 */
data class NutrientValues(
    val caloriesKcal: Double?,
    val sugarG: Double?,
    val sodiumMg: Double?,
    val basis: NutrientBasis = NutrientBasis.Unknown,
    val rawLabelText: String? = null,
)

enum class NutrientBasis {
    Per100g,
    PerServing,
    Unknown,
}
