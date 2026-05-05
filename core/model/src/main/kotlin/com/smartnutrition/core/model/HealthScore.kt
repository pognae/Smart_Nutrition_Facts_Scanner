package com.smartnutrition.core.model

/**
 * 0~100 건강 점수. [factors]는 점수 산정에 사용된 감점/가점 요약.
 */
data class HealthScore(
    val score: Int,
    val label: String,
    val factors: List<ScoreFactor> = emptyList(),
)

data class ScoreFactor(
    val name: String,
    val impact: Int,
    val detail: String,
)
