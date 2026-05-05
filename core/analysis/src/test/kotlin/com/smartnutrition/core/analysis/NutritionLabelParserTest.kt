package com.smartnutrition.core.analysis

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class NutritionLabelParserTest {

    private val parser = NutritionLabelParser()

    @Test
    fun `korean label sample`() {
        val text = """
            영양정보 100g당
            열량 320 kcal
            당류 12g
            나트륨 450mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(320.0, n.caloriesKcal!!, 0.01)
        assertEquals(12.0, n.sugarG!!, 0.01)
        assertEquals(450.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `english label sample`() {
        val text = """
            Nutrition Facts
            Per 100g
            Energy 210 kcal
            Of which sugars 8 g
            Sodium 300 mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertNotNull(n.caloriesKcal)
        assertEquals(210.0, n.caloriesKcal!!, 0.01)
        assertEquals(8.0, n.sugarG!!, 0.01)
        assertEquals(300.0, n.sodiumMg!!, 0.01)
    }
}
