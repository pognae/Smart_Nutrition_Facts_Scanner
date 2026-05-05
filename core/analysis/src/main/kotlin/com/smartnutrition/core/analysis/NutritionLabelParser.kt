package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.NutrientBasis
import com.smartnutrition.core.model.NutrientValues
import com.smartnutrition.core.model.ParseConfidence

/**
 * OCR 텍스트에서 열량(칼로리), 당류, 나트륨을 추출합니다.
 * 한국·영어 라벨의 흔한 표기를 정규식으로 매칭합니다. (다른 앱에서도 재사용)
 */
class NutritionLabelParser {

    fun parse(ocrText: String): Pair<NutrientValues, ParseConfidence> {
        val normalized = ocrText
            .replace('\u00A0', ' ')
            .lines()
            .joinToString("\n") { it.trim() }

        val basis = detectBasis(normalized)

        val calories = findFirstDouble(
            normalized,
            listOf(
                Regex("""(?:열량|에너지|칼로리)[^\d]{0,24}(\d+(?:[.,]\d+)?)\s*(?:kcal|Kcal|㎉|키로칼로리)?""", RegexOption.IGNORE_CASE),
                Regex("""(?:energy|calories?)[^\d]{0,24}(\d+(?:[.,]\d+)?)\s*(?:kcal)?""", RegexOption.IGNORE_CASE),
                Regex("""(\d+(?:[.,]\d+)?)\s*kcal""", RegexOption.IGNORE_CASE),
            ),
        )

        val sugar = findFirstDouble(
            normalized,
            listOf(
                Regex("""당류[^\d]{0,24}(\d+(?:[.,]\d+)?)\s*(?:g|G|ｇ|그람)?"""),
                Regex("""(?:당\s*류|sugar|of which sugars?)[^\d]{0,40}(\d+(?:[.,]\d+)?)\s*(?:g|G)?""", RegexOption.IGNORE_CASE),
            ),
        )

        val sodium = findSodiumMg(normalized)

        val foundCount = listOfNotNull(calories, sugar, sodium).size
        val confidence = when {
            foundCount >= 3 -> ParseConfidence.High
            foundCount == 2 -> ParseConfidence.Partial
            else -> ParseConfidence.Low
        }

        return NutrientValues(
            caloriesKcal = calories,
            sugarG = sugar,
            sodiumMg = sodium,
            basis = basis,
            rawLabelText = ocrText,
        ) to confidence
    }

    private fun detectBasis(text: String): NutrientBasis {
        if (PER_100.any { text.contains(it, ignoreCase = true) } || text.contains("100g", ignoreCase = true)) {
            return NutrientBasis.Per100g
        }
        if (PER_SERVING.any { text.contains(it, ignoreCase = true) }) {
            return NutrientBasis.PerServing
        }
        return NutrientBasis.Unknown
    }

    private fun findSodiumMg(text: String): Double? {
        val direct = findFirstDouble(
            text,
            listOf(
                Regex("""나트륨[^\d]{0,24}(\d+(?:[.,]\d+)?)\s*(?:mg|㎎|밀리그램|M)?"""),
                Regex("""sodium[^\d]{0,40}(\d+(?:[.,]\d+)?)\s*(?:mg)?""", RegexOption.IGNORE_CASE),
            ),
        )
        if (direct != null) return direct

        // g 단위 나트륨 (드묾) → mg 환산
        val g = findFirstDouble(
            text,
            listOf(
                Regex("""나트륨[^\d]{0,24}(\d+(?:[.,]\d+)?)\s*g""", RegexOption.IGNORE_CASE),
            ),
        )
        return g?.let { it * 1000.0 }
    }

    private fun findFirstDouble(text: String, patterns: List<Regex>): Double? {
        for (p in patterns) {
            val m = p.find(text) ?: continue
            val g = m.groupValues.getOrNull(1) ?: continue
            val n = g.replace(',', '.').toDoubleOrNull() ?: continue
            if (n >= 0) return n
        }
        return null
    }

    private companion object {
        val PER_100 = listOf("100g", "100 g", "100G", "100g당", "100g 당", "100㎍", "100 g 당", "퍼 100g")
        val PER_SERVING = listOf("1회", "1회제공량", "1제공량", "1봉", "1포", "1스푼", "1장", "1접시", "1인분", "1 serving", "per serving")
    }
}
