package com.smartnutrition.core.analysis

/**
 * ML Kit OCR 결과의 흔한 오인식·표기 변형을 정리합니다.
 */
internal object OcrTextNormalizer {

    fun normalize(raw: String): String {
        var text = raw
            .replace('\u00A0', ' ')
            .replace('\u200B', ' ')
            .replace('\uFEFF', ' ')

        text = text.map { ch ->
            when (ch.code) {
                in FULLWIDTH_DIGIT_START..FULLWIDTH_DIGIT_END ->
                    ('0'.code + (ch.code - FULLWIDTH_DIGIT_START)).toChar()
                in FULLWIDTH_LATIN_UPPER_START..FULLWIDTH_LATIN_UPPER_END ->
                    ('A'.code + (ch.code - FULLWIDTH_LATIN_UPPER_START)).toChar()
                in FULLWIDTH_LATIN_LOWER_START..FULLWIDTH_LATIN_LOWER_END ->
                    ('a'.code + (ch.code - FULLWIDTH_LATIN_LOWER_START)).toChar()
                else -> ch
            }
        }.joinToString("")

        text = text
            .replace(Regex("""k\s*c\s*a\s*[l1I|]\b""", RegexOption.IGNORE_CASE), "kcal")
            .replace(Regex("""k\s*c\s*a\s*1""", RegexOption.IGNORE_CASE), "kcal")
            .replace(Regex("""m\s*g\b""", RegexOption.IGNORE_CASE), "mg")
            .replace(Regex("""m\s*9\b""", RegexOption.IGNORE_CASE), "mg")
            .replace(Regex("""㎎|㎜|rn\s*g""", RegexOption.IGNORE_CASE), "mg")
            .replace(Regex("""\bg\s*(?=\s|$|[,)])"""), "g")
            .replace(Regex("""(\d)\s+g\b"""), "$1g")
            .replace(Regex("""(\d)\s+mg\b"""), "$1mg")
            .replace(Regex("""(\d)\s+kcal\b""", RegexOption.IGNORE_CASE), "$1kcal")

        // 한글·영문 키워드 공백·오인식 보정
        text = text
            .replace(Regex("""나\s*트\s*[림뮴륨]\s*"""), "나트륨 ")
            .replace(Regex("""나트\s*[림뮴륨]"""), "나트륨")
            .replace(Regex("""당\s*류"""), "당류")
            .replace(Regex("""염\s*량|열러|열량"""), "열량")
            .replace(Regex("""에\s*너\s*지"""), "에너지")
            .replace(Regex("""칼\s*로\s*리"""), "칼로리")
            .replace(Regex("""탄\s*수\s*화\s*물"""), "탄수화물")
            .replace(Regex("""식\s*염\s*상\s*당\s*량"""), "식염상당량")
            .replace(Regex("""s\s*o\s*d\s*i\s*u\s*m""", RegexOption.IGNORE_CASE), "sodium")
            .replace(Regex("""s\s*u\s*g\s*a\s*r\s*s?""", RegexOption.IGNORE_CASE), "sugars")
            .replace(Regex("""c\s*a\s*l\s*o\s*r\s*i\s*e\s*s?""", RegexOption.IGNORE_CASE), "calories")
            .replace(Regex("""total\s+sugars?""", RegexOption.IGNORE_CASE), "total sugars")
            .replace(Regex("""added\s+sugars?""", RegexOption.IGNORE_CASE), "added sugars")

        return text.lines()
            .joinToString("\n") { it.trim() }
            .replace(Regex("""[ \t]+"""), " ")
    }

    fun compact(line: String): String = line
        .replace(" ", "")
        .replace("\u00A0", "")
        .lowercase()

    private const val FULLWIDTH_DIGIT_START = 0xFF10
    private const val FULLWIDTH_DIGIT_END = 0xFF19
    private const val FULLWIDTH_LATIN_UPPER_START = 0xFF21
    private const val FULLWIDTH_LATIN_UPPER_END = 0xFF3A
    private const val FULLWIDTH_LATIN_LOWER_START = 0xFF41
    private const val FULLWIDTH_LATIN_LOWER_END = 0xFF5A
}
