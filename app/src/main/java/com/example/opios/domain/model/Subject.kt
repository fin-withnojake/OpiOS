package com.example.opios.domain.model

data class DetailItem(
    val name: String,
    val type: String,
    val score: String,
    val date: String,
    val maxScore: Int = 0
) {
    val isCompleted: Boolean
        get() = score.isNotEmpty() && score != "—"
}

data class Subject(
    val id: Int,
    val name: String,
    val examType: String,
    val grade: String,
    val teacher: String = "",
    val details: List<DetailItem>
) {
    val progress: Float
        get() = if (isFinished) {
            1f
        } else {
            (currentSum?.div(100.0)?.toFloat() ?: 0f).coerceIn(0f, 1f)
        }

    val isFinished: Boolean
        get() = grade.isNotEmpty() && grade != "—"

    val currentSum: Double?
        get() {
            val scores = details.mapNotNull { it.score.toDoubleOrNull() }
            return if (scores.isNotEmpty()) scores.sum() else null
        }

    val scoreForColor: Double?
        get() = if (isFinished) {
            gradeToNumeric(grade)
        } else {
            currentSum
        }

    private fun gradeToNumeric(grade: String): Double? {
        val trimmed = grade.trim()
        return when {
            trimmed.contains("Зачтено", ignoreCase = true) -> 100.0
            Regex("5[AaАа+]?").matches(trimmed) -> 100.0
            Regex("4[BbC]?").matches(trimmed) -> 80.0
            Regex("3[DdE]?").matches(trimmed) -> 65.0
            Regex("2[FfX]?").matches(trimmed) -> 50.0
            trimmed.toDoubleOrNull() != null -> trimmed.toDouble()
            else -> null
        }
    }
}

data class Semester(
    val key: String,
    val label: String,
    val subjects: List<Subject>
)