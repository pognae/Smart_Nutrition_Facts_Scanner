package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.AppLanguage
import com.smartnutrition.core.model.HealthScore
import com.smartnutrition.core.model.NutrientBasis
import com.smartnutrition.core.model.NutrientValues
import com.smartnutrition.core.model.ScoreFactor

/**
 * 영양 수치 기반 단순 가중 감점 모델. (서버 AI로 교체 가능)
 */
class HealthScoreCalculator {

    fun calculate(values: NutrientValues, language: AppLanguage = AppLanguage.Korean): HealthScore {
        val copy = HealthScoreCopy(language)
        var score = 100
        val factors = mutableListOf<ScoreFactor>()

        val cal = values.caloriesKcal
        if (cal != null) {
            val tier = caloriesTier(cal, values.basis)
            score -= tier.penalty
            factors += ScoreFactor(copy.factorCalories, -tier.penalty, copy.caloriesTier(cal, tier.penalty))
        } else {
            factors += ScoreFactor(copy.factorCalories, 0, copy.caloriesNotFound())
        }

        val sugar = values.sugarG
        if (sugar != null) {
            val tier = sugarTier(sugar)
            score -= tier.penalty
            factors += ScoreFactor(copy.factorSugar, -tier.penalty, copy.sugarTier(sugar, tier.penalty))
        } else {
            factors += ScoreFactor(copy.factorSugar, 0, copy.nutrientNotFound())
        }

        val sodium = values.sodiumMg
        if (sodium != null) {
            val tier = sodiumTier(sodium)
            score -= tier.penalty
            factors += ScoreFactor(copy.factorSodium, -tier.penalty, copy.sodiumTier(sodium, tier.penalty))
        } else {
            factors += ScoreFactor(copy.factorSodium, 0, copy.nutrientNotFound())
        }

        score = score.coerceIn(0, 100)
        return HealthScore(score = score, label = copy.bandLabel(score), factors = factors)
    }

    private fun caloriesTier(value: Double, basis: NutrientBasis): Tier {
        val v = if (basis == NutrientBasis.PerServing) value else value
        return when {
            v >= 500 -> Tier(35)
            v >= 400 -> Tier(25)
            v >= 300 -> Tier(15)
            v >= 200 -> Tier(8)
            else -> Tier(0)
        }
    }

    private fun sugarTier(valueG: Double): Tier = when {
        valueG >= 25 -> Tier(35)
        valueG >= 15 -> Tier(25)
        valueG >= 10 -> Tier(15)
        valueG >= 5 -> Tier(8)
        else -> Tier(0)
    }

    private fun sodiumTier(valueMg: Double): Tier = when {
        valueMg >= 900 -> Tier(35)
        valueMg >= 600 -> Tier(25)
        valueMg >= 400 -> Tier(15)
        valueMg >= 200 -> Tier(8)
        else -> Tier(0)
    }

    private data class Tier(val penalty: Int)
}
