package com.example.opios.presentation.common.theme

import androidx.compose.ui.graphics.Color

/**
 * Цвета для оценок (зачётка)
 */
fun getColorForGrade(grade: String): Color {
    val num = grade.toDoubleOrNull()
    return when {
        grade.contains("Зачтено") -> Color(0xFF43A047) // ярко-зелёный
        num != null -> when {
            num <= 50 -> Color(0xFFEF5350)   // ярко-красный
            num <= 65 -> Color(0xFFFFA726)   // ярко-оранжевый
            num <= 75 -> Color(0xFFF5D033)   // жёлтый (оставляем)
            num <= 85 -> Color(0xFF5ED563)   // светло-зелёный
            else -> Color(0xFF43A047)        // зелёный
        }
        else -> Color(0xFF43A047)
    }
}

/**
 * Цвета для типов занятий (расписание)
 */
fun getTypeColor(type: String): Color {
    return when (type.lowercase()) {
        "лекция" -> Color(0xFF5CA8E6)
        "практика" -> Color(0xFF81AF46)
        "лабораторная" -> Color(0xFFE6B85C)
        "семинар" -> Color(0xFFB85CE6)
        "физкультура" -> Color(0xFF4F46E5)
        "экзамен", "зачёт" -> Color(0xFFE65C5C)
        "СВОИ ДЕЛА" -> Color(0xFFE68C5C)
        else -> Color(0xFF4F46E5) // primary
    }
}

/**
 * Фоновый цвет для карточки занятия (с альфой)
 */
fun getLessonBackgroundColor(type: String, isCurrent: Boolean): Color {
    val baseColor = getTypeColor(type)
    return if (isCurrent) {
        baseColor.copy(alpha = 0.45f)
    } else {
        baseColor.copy(alpha = 0.15f)
    }
}