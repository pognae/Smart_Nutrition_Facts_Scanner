package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.HealthScore
import com.smartnutrition.core.model.NutrientValues
import com.smartnutrition.core.model.ScoreFactor

/**
 * 영양 수치 기반 단순 가중 감점 모델. (서버 AI로 교체 가능)
 * 비교 기준은 대략 [식품 표시 기준] 내량표 단위에 맞춘 경험적 임계값입니다.
 */
class HealthScoreCalculator {

    fun calculate(values: NutrientValues): HealthScore {
        var score = 100
        val factors = mutableListOf<ScoreFactor>()

        val cal = values.caloriesKcal
        if (cal != null) {
            val tier = caloriesTier(cal)
            score -= tier.penalty
            factors += ScoreFactor("열량(칼로리)", -tier.penalty, tier.detail)
        } else {
            factors += ScoreFactor("열량(칼로리)", 0, "표에서 수치를 찾지 못함 — 스캔을 다시 시도해 주세요.")
        }

        val sugar = values.sugarG
        if (sugar != null) {
            val tier = sugarTier(sugar)
            score -= tier.penalty
            factors += ScoreFactor("당류", -tier.penalty, tier.detail)
        } else {
            factors += ScoreFactor("당류", 0, "표에서 수치를 찾지 못함.")
        }

        val sodium = values.sodiumMg
        if (sodium != null) {
            val tier = sodiumTier(sodium)
            score -= tier.penalty
            factors += ScoreFactor("나트륨", -tier.penalty, tier.detail)
        } else {
            factors += ScoreFactor("나트륨", 0, "표에서 수치를 찾지 못함.")
        }

        score = score.coerceIn(0, 100)
        val label = bandLabel(score)
        return HealthScore(score = score, label = label, factors = factors)
    }

    private fun caloriesTier(value: Double): Tier {
        val v = if (basis == NutrientBasis.PerServing) value else value
        return when {
            v >= 500 -> Tier(35, "매우 높은 열량 (${fmt(v)} kcal)")
            v >= 400 -> Tier(25, "높은 열량 (${fmt(v)} kcal)")
            v >= 300 -> Tier(15, "다소 높은 열량 (${fmt(v)} kcal)")
            v >= 200 -> Tier(8, "보통 열량 (${fmt(v)} kcal)")
            else -> Tier(0, "상대적으로 낮은 열량 (${fmt(v)} kcal)")
        }
    }

    private fun sugarTier(valueG: Double): Tier {
        val v = valueG
        return when {
            v >= 25 -> Tier(35, "당류 매우 높음 (${fmt(v)} g)")
            v >= 15 -> Tier(25, "당류 높음 (${fmt(v)} g)")
            v >= 10 -> Tier(15, "당류 다소 높음 (${fmt(v)} g)")
            v >= 5 -> Tier(8, "당류 보통 (${fmt(v)} g)")
            else -> Tier(0, "당류 낮음 (${fmt(v)} g)")
        }
    }

    private fun sodiumTier(valueMg: Double): Tier {
        val v = valueMg
        return when {
            v >= 900 -> Tier(35, "나트륨 매우 높음 (${fmtInt(v)} mg)")
            v >= 600 -> Tier(25, "나트륨 높음 (${fmtInt(v)} mg)")
            v >= 400 -> Tier(15, "나트륨 다소 높음 (${fmtInt(v)} mg)")
            v >= 200 -> Tier(8, "나트륨 보통 (${fmtInt(v)} mg)")
            else -> Tier(0, "나트륨 낮음 (${fmtInt(v)} mg)")
        }
    }

    private fun bandLabel(score: Int): String = when {
        score >= 80 -> "양호"
        score >= 60 -> "보통"
        score >= 40 -> "주의"
        else -> "개선 권장"
    }

    private fun fmt(n: Double): String =
        if (n % 1.0 == 0.0) n.toInt().toString() else String.format("%.1f", n)

    private fun fmtInt(n: Double): String = kotlin.math.round(n).toInt().toString()

    private data class Tier(val penalty: Int, val detail: String)
}
