package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.NutrientBasis
import com.smartnutrition.core.model.NutrientValues
import com.smartnutrition.core.model.ParseConfidence

/**
 * OCR 텍스트에서 열량(칼로리), 당류, 나트륨을 추출합니다.
 * 한국·영어 라벨과 OCR 오인식 패턴을 다중 전략으로 매칭합니다.
 */
class NutritionLabelParser {

    fun parse(ocrText: String): Pair<NutrientValues, ParseConfidence> {
        val normalized = OcrTextNormalizer.normalize(ocrText)
        val lines = normalized.lines().filter { it.isNotBlank() }
        val basis = detectBasis(normalized)

        val calories = findCalories(normalized, lines)
        val sugar = findSugar(normalized, lines)
        val sodium = findSodiumMg(normalized, lines)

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

    private fun findCalories(text: String, lines: List<String>): Double? {
        val global = findFirstDouble(
            text,
            listOf(
                Regex("""(?:열량|에너지|칼로리)[^\d\n]{0,40}(\d+(?:[.,]\d+)?)\s*(?:kcal|Kcal|㎉|키로칼로리)?""", RegexOption.IGNORE_CASE),
                Regex("""(?:energy|calories?|cal\.?)[^\d\n]{0,40}(\d+(?:[.,]\d+)?)\s*(?:kcal)?""", RegexOption.IGNORE_CASE),
                Regex("""(\d+(?:[.,]\d+)?)\s*kcal\b""", RegexOption.IGNORE_CASE),
                Regex("""(\d+(?:[.,]\d+)?)\s*kcal\b[^\n]{0,24}(?:열량|에너지|칼로리|energy|calories?)""", RegexOption.IGNORE_CASE),
            ),
        )
        if (global != null) return global

        return findNearKeyword(
            lines = lines,
            keywordPredicates = CALORIE_KEYWORDS,
            extractors = listOf(
                lineValueExtractor("""(\d+(?:[.,]\d+)?)\s*(?:kcal|Kcal|㎉)?"""),
                lineValueExtractor("""(\d+(?:[.,]\d+)?)(?:\s|$)"""),
            ),
            validator = { it in 0.0..2000.0 },
        )
    }

    private fun findSugar(text: String, lines: List<String>): Double? {
        val global = findFirstDouble(
            text,
            listOf(
                Regex("""당류[^\d\n]{0,40}(\d+(?:[.,]\d+)?)\s*(?:g|G|ｇ|그람|gram)?"""),
                Regex("""(?:당\s*류|total\s+sugars?|added\s+sugars?|includes?\s+sugars?|sugars?|of which sugars?)[^\d\n]{0,40}(\d+(?:[.,]\d+)?)\s*(?:g|G|gram)?""", RegexOption.IGNORE_CASE),
                Regex("""(\d+(?:[.,]\d+)?)\s*g\b[^\n]{0,24}(?:당류|sugar)""", RegexOption.IGNORE_CASE),
            ),
        )
        if (global != null) return global

        return findNearKeyword(
            lines = lines,
            keywordPredicates = SUGAR_KEYWORDS,
            extractors = listOf(
                lineValueExtractor("""(\d+(?:[.,]\d+)?)\s*(?:g|G|ｇ|그람|gram)?"""),
            ),
            validator = { it in 0.0..200.0 },
        )
    }

    private fun findSodiumMg(text: String, lines: List<String>): Double? {
        findSodiumNearKeyword(lines)?.let { return it }

        val global = findFirstDouble(
            text,
            listOf(
                Regex("""(?:나트륨|나트륨\s*\(\s*Na\s*\)|sodium)[^\d\n]{0,20}(\d+(?:[.,]\d+)?)\s*(?:mg|㎎|밀리그램)\b""", RegexOption.IGNORE_CASE),
                Regex("""(\d+(?:[.,]\d+)?)\s*(?:mg|㎎|밀리그램)\b[^\n]{0,16}(?:나트륨|나트륨\s*\(\s*Na\s*\)|sodium)""", RegexOption.IGNORE_CASE),
            ),
        )
        if (global != null) return global

        val gDirect = findFirstDouble(
            text,
            listOf(
                Regex("""(?:나트륨|sodium)[^\d\n]{0,20}(\d+(?:[.,]\d+)?)\s*g\b""", RegexOption.IGNORE_CASE),
            ),
        )
        if (gDirect != null) return gDirect * 1000.0

        val saltG = findFirstDouble(
            text,
            listOf(
                Regex("""식염상당량[^\d\n]{0,20}(\d+(?:[.,]\d+)?)\s*g\b"""),
                Regex("""(\d+(?:[.,]\d+)?)\s*g\b[^\n]{0,16}식염상당량"""),
            ),
        ) ?: findNearKeyword(
            lines = lines,
            keywordPredicates = SALT_KEYWORDS,
            extractors = listOf(lineValueExtractor("""(\d+(?:[.,]\d+)?)\s*g\b""")),
            validator = { it in 0.0..50.0 },
        )
        if (saltG != null) return saltG * SALT_TO_SODIUM_MG

        return null
    }

    private fun findSodiumNearKeyword(lines: List<String>): Double? {
        for (index in lines.indices) {
            if (!SODIUM_KEYWORDS.any { it(lines[index]) }) continue

            extractSodiumFromLine(lines[index])?.let { return it }

            for (distance in 1..2) {
                val before = index - distance
                val after = index + distance
                if (before in lines.indices) {
                    extractSodiumFromLine(lines[before])?.let { return it }
                }
                if (after in lines.indices) {
                    extractSodiumFromLine(lines[after])?.let { return it }
                }
            }
        }
        return null
    }

    private fun extractSodiumFromLine(line: String): Double? {
        lineValueExtractor("""(\d+(?:[.,]\d+)?)\s*(?:mg|㎎|밀리그램)\b""")(line)?.let { value ->
            if (value in 0.0..5000.0) return value
        }
        lineValueExtractor("""(\d+(?:[.,]\d+)?)\s*g\b""")(line)?.let { value ->
            if (value in 0.0..10.0) return value * 1000.0
        }
        return null
    }

    private fun findNearKeyword(
        lines: List<String>,
        keywordPredicates: List<(String) -> Boolean>,
        extractors: List<(String) -> Double?>,
        validator: (Double) -> Boolean,
        windowRadius: Int = 2,
    ): Double? {
        for (index in lines.indices) {
            val line = lines[index]
            if (!keywordPredicates.any { it(line) }) continue

            for (extractor in extractors) {
                val sameLine = extractor(line)
                if (sameLine != null && validator(sameLine)) return sameLine
            }

            for (distance in 1..windowRadius) {
                for (candidateIndex in listOf(index - distance, index + distance)) {
                    if (candidateIndex !in lines.indices) continue
                    for (extractor in extractors) {
                        val value = extractor(lines[candidateIndex]) ?: continue
                        if (validator(value)) return value
                    }
                }
            }
        }
        return null
    }

    private fun lineValueExtractor(pattern: String): (String) -> Double? = { line ->
        Regex(pattern, RegexOption.IGNORE_CASE).find(line)?.groupValues?.getOrNull(1)?.toNormalizedDouble()
    }

    private fun findFirstDouble(text: String, patterns: List<Regex>): Double? {
        for (pattern in patterns) {
            val match = pattern.find(text) ?: continue
            val raw = match.groupValues.getOrNull(1) ?: continue
            val value = raw.toNormalizedDouble() ?: continue
            if (value >= 0) return value
        }
        return null
    }

    private fun String.toNormalizedDouble(): Double? {
        val cleaned = replace(',', '.')
            .replace(Regex("""[^\d.]"""), "")
        if (cleaned.isBlank()) return null
        return cleaned.toDoubleOrNull()
    }

    private companion object {
        const val SALT_TO_SODIUM_MG = 393.4

        val PER_100 = listOf(
            "100g", "100 g", "100G", "100g당", "100g 당", "100 g 당", "퍼 100g",
            "per 100g", "per 100 g",
        )
        val PER_SERVING = listOf(
            "1회", "1회제공량", "1제공량", "1봉", "1포", "1스푼", "1장", "1접시", "1인분",
            "1 serving", "per serving", "serving size", "servings per container",
        )

        val CALORIE_KEYWORDS: List<(String) -> Boolean> = listOf(
            { line -> OcrTextNormalizer.compact(line).contains("열량") },
            { line -> OcrTextNormalizer.compact(line).contains("에너지") },
            { line -> line.contains("칼로리", ignoreCase = true) },
            { line -> line.contains("energy", ignoreCase = true) },
            { line -> Regex("""\bcalories?\b""", RegexOption.IGNORE_CASE).containsMatchIn(line) },
            { line -> line.contains("kcal", ignoreCase = true) },
        )

        val SUGAR_KEYWORDS: List<(String) -> Boolean> = listOf(
            { line -> OcrTextNormalizer.compact(line).contains("당류") },
            { line -> Regex("""\bsugars?\b""", RegexOption.IGNORE_CASE).containsMatchIn(line) },
            { line -> line.contains("total sugar", ignoreCase = true) },
            { line -> line.contains("added sugar", ignoreCase = true) },
        )

        val SODIUM_KEYWORDS: List<(String) -> Boolean> = listOf(
            { line -> OcrTextNormalizer.compact(line).contains("나트륨") },
            { line -> line.contains("나트륨", ignoreCase = true) },
            { line -> Regex("""\(Na\)""", RegexOption.IGNORE_CASE).containsMatchIn(line) },
            { line -> Regex("""\bsodium\b""", RegexOption.IGNORE_CASE).containsMatchIn(line) },
        )

        val SALT_KEYWORDS: List<(String) -> Boolean> = listOf(
            { line -> OcrTextNormalizer.compact(line).contains("식염상당량") },
            { line -> line.contains("salt equivalent", ignoreCase = true) },
            { line -> Regex("""\bsalt\b""", RegexOption.IGNORE_CASE).containsMatchIn(line) },
        )
    }
}
