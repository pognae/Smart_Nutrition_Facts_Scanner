package com.smartnutrition.core.analysis

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class OcrTextNormalizerTest {

    @Test
    fun `normalizes fullwidth digits and ocr typos`() {
        val normalized = OcrTextNormalizer.normalize(
            """
            나 트 륨 ５８０ m 9
            열량 ３２０ kca1
            """.trimIndent(),
        )

        assertTrue(normalized.contains("나트륨"))
        assertTrue(normalized.contains("580") && normalized.contains("mg"))
        assertTrue(normalized.contains("320") && normalized.contains("kcal"))
    }

    @Test
    fun `compact removes spaces for keyword matching`() {
        assertEquals("나트륨580mg", OcrTextNormalizer.compact("나 트 륨 580mg"))
    }
}
