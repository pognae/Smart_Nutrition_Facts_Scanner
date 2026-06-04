package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.AppLanguage

internal class HealthScoreCopy(private val language: AppLanguage) {

    val factorCalories: String
        get() = if (language == AppLanguage.Korean) "열량(칼로리)" else "Calories"

    val factorSugar: String
        get() = if (language == AppLanguage.Korean) "당류" else "Sugars"

    val factorSodium: String
        get() = if (language == AppLanguage.Korean) "나트륨" else "Sodium"

    fun caloriesNotFound(): String = when (language) {
        AppLanguage.Korean -> "표에서 수치를 찾지 못함 — 스캔을 다시 시도해 주세요."
        AppLanguage.English -> "Value not found on label — please scan again."
    }

    fun nutrientNotFound(): String = when (language) {
        AppLanguage.Korean -> "표에서 수치를 찾지 못함."
        AppLanguage.English -> "Value not found on label."
    }

    fun bandLabel(score: Int): String = when (language) {
        AppLanguage.Korean -> when {
            score >= 80 -> "양호"
            score >= 60 -> "보통"
            score >= 40 -> "주의"
            else -> "개선 권장"
        }
        AppLanguage.English -> when {
            score >= 80 -> "Good"
            score >= 60 -> "Fair"
            score >= 40 -> "Caution"
            else -> "Needs improvement"
        }
    }

    fun caloriesTier(value: Double, penalty: Int): String = when (language) {
        AppLanguage.Korean -> when (penalty) {
            35 -> "매우 높은 열량 (${fmt(value)} kcal)"
            25 -> "높은 열량 (${fmt(value)} kcal)"
            15 -> "다소 높은 열량 (${fmt(value)} kcal)"
            8 -> "보통 열량 (${fmt(value)} kcal)"
            else -> "상대적으로 낮은 열량 (${fmt(value)} kcal)"
        }
        AppLanguage.English -> when (penalty) {
            35 -> "Very high calories (${fmt(value)} kcal)"
            25 -> "High calories (${fmt(value)} kcal)"
            15 -> "Moderately high calories (${fmt(value)} kcal)"
            8 -> "Average calories (${fmt(value)} kcal)"
            else -> "Relatively low calories (${fmt(value)} kcal)"
        }
    }

    fun sugarTier(value: Double, penalty: Int): String = when (language) {
        AppLanguage.Korean -> when (penalty) {
            35 -> "당류 매우 높음 (${fmt(value)} g)"
            25 -> "당류 높음 (${fmt(value)} g)"
            15 -> "당류 다소 높음 (${fmt(value)} g)"
            8 -> "당류 보통 (${fmt(value)} g)"
            else -> "당류 낮음 (${fmt(value)} g)"
        }
        AppLanguage.English -> when (penalty) {
            35 -> "Very high sugars (${fmt(value)} g)"
            25 -> "High sugars (${fmt(value)} g)"
            15 -> "Moderately high sugars (${fmt(value)} g)"
            8 -> "Average sugars (${fmt(value)} g)"
            else -> "Low sugars (${fmt(value)} g)"
        }
    }

    fun sodiumTier(value: Double, penalty: Int): String = when (language) {
        AppLanguage.Korean -> when (penalty) {
            35 -> "나트륨 매우 높음 (${fmtInt(value)} mg)"
            25 -> "나트륨 높음 (${fmtInt(value)} mg)"
            15 -> "나트륨 다소 높음 (${fmtInt(value)} mg)"
            8 -> "나트륨 보통 (${fmtInt(value)} mg)"
            else -> "나트륨 낮음 (${fmtInt(value)} mg)"
        }
        AppLanguage.English -> when (penalty) {
            35 -> "Very high sodium (${fmtInt(value)} mg)"
            25 -> "High sodium (${fmtInt(value)} mg)"
            15 -> "Moderately high sodium (${fmtInt(value)} mg)"
            8 -> "Average sodium (${fmtInt(value)} mg)"
            else -> "Low sodium (${fmtInt(value)} mg)"
        }
    }

    private fun fmt(n: Double): String =
        if (n % 1.0 == 0.0) n.toInt().toString() else String.format("%.1f", n)

    private fun fmtInt(n: Double): String = kotlin.math.round(n).toInt().toString()
}
