package com.smartnutrition.core.analysis

import com.smartnutrition.core.model.ParseConfidence
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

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

        val (n, confidence) = parser.parse(text)
        assertEquals(320.0, n.caloriesKcal!!, 0.01)
        assertEquals(12.0, n.sugarG!!, 0.01)
        assertEquals(450.0, n.sodiumMg!!, 0.01)
        assertEquals(ParseConfidence.High, confidence)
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
        assertEquals(210.0, n.caloriesKcal!!, 0.01)
        assertEquals(8.0, n.sugarG!!, 0.01)
        assertEquals(300.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `sodium value on next line`() {
        val text = """
            영양정보
            열량 250kcal
            나트륨
            580mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(580.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `sodium value before label`() {
        val text = """
            450 mg
            나트륨
            열량 210 kcal
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(450.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `sodium with Na prefix`() {
        val text = """
            영양정보 1회 제공량
            열량 180kcal
            나트륨(Na) 720mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(720.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `compact sodium without spaces`() {
        val text = "영양정보\n열량320kcal\n당류8g\n나트륨580mg"
        val (n, _) = parser.parse(text)
        assertEquals(580.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `ocr split korean sodium keyword`() {
        val text = """
            영양정보
            열량 300 kcal
            나 트 륨 390 mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(390.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `fullwidth sodium digits`() {
        val text = """
            영양정보
            나트륨 ４５０mg
            열량 ２００kcal
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(450.0, n.sodiumMg!!, 0.01)
        assertEquals(200.0, n.caloriesKcal!!, 0.01)
    }

    @Test
    fun `ocr mg typo m9`() {
        val text = """
            영양정보
            나트륨 620 m9
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(620.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `ocr kcal typo kca1`() {
        val text = """
            영양정보
            열량 320 kca1
            나트륨 200mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(320.0, n.caloriesKcal!!, 0.01)
    }

    @Test
    fun `table column order reversed`() {
        val text = """
            영양정보
            580mg
            나트륨
            12g
            당류
            250kcal
            열량
        """.trimIndent()

        val (n, confidence) = parser.parse(text)
        assertEquals(250.0, n.caloriesKcal!!, 0.01)
        assertEquals(12.0, n.sugarG!!, 0.01)
        assertEquals(580.0, n.sodiumMg!!, 0.01)
        assertEquals(ParseConfidence.High, confidence)
    }

    @Test
    fun `realistic noisy ocr block`() {
        val text = """
            영양정보 1회 제공량(30g)
            열량        135 kcal
            나트륨      510 mg
            당류        11 g
            탄수화물    20 g
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(135.0, n.caloriesKcal!!, 0.01)
        assertEquals(11.0, n.sugarG!!, 0.01)
        assertEquals(510.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `salt equivalent converts to sodium`() {
        val text = """
            영양정보 100g당
            열량 400 kcal
            당류 20g
            식염상당량 1.5g
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertNotNull(n.sodiumMg)
        assertEquals(590.1, n.sodiumMg!!, 1.0)
    }

    @Test
    fun `sodium in grams converts to mg`() {
        val text = """
            영양정보
            나트륨 0.45g
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(450.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `does not confuse unrelated mg values without sodium context`() {
        val text = """
            철 8mg
            칼슘 200mg
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertNull(n.sodiumMg)
    }

    @Test
    fun `us nutrition facts label`() {
        val text = """
            Nutrition Facts
            Serving Size 1 cup (240ml)
            Calories 150
            Total Sugars 12g
            Sodium 470mg
        """.trimIndent()

        val (n, confidence) = parser.parse(text)
        assertEquals(150.0, n.caloriesKcal!!, 0.01)
        assertEquals(12.0, n.sugarG!!, 0.01)
        assertEquals(470.0, n.sodiumMg!!, 0.01)
        assertEquals(ParseConfidence.High, confidence)
    }

    @Test
    fun `single line nutrition table`() {
        val text = "영양정보 열량 280kcal 당류 9g 나트륨 430mg"
        val (n, _) = parser.parse(text)
        assertEquals(280.0, n.caloriesKcal!!, 0.01)
        assertEquals(9.0, n.sugarG!!, 0.01)
        assertEquals(430.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `ocr misread sodium keyword`() {
        val text = """
            영양정보 100g당
            열량 280 kcal
            나트림 510 mg
            당류 7g
        """.trimIndent()

        val (n, _) = parser.parse(text)
        assertEquals(510.0, n.sodiumMg!!, 0.01)
    }

    @Test
    fun `two column label with extra spaces`() {
        val text = """
            | 영양정보          1회 제공량(28g) |
            | 열량              132 kcal       |
            | 나트륨            380 mg       |
            | 당류              6 g          |
        """.trimIndent()

        val (n, confidence) = parser.parse(text)
        assertEquals(132.0, n.caloriesKcal!!, 0.01)
        assertEquals(6.0, n.sugarG!!, 0.01)
        assertEquals(380.0, n.sodiumMg!!, 0.01)
        assertEquals(ParseConfidence.High, confidence)
    }
}
