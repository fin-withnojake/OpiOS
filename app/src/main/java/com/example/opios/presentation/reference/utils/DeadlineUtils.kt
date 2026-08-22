package com.example.opios.presentation.reference.utils

import androidx.compose.ui.graphics.Color
import com.example.opios.presentation.reference.WorkItem
import java.text.SimpleDateFormat
import java.util.*

fun getDaysUntilDeadline(dueDate: String?): Int? {
    if (dueDate == null) return null
    // Ожидаем ровно 8 цифр
    if (dueDate.length != 8 || !dueDate.all { it.isDigit() }) return null

    return try {
        // Парсим как ddMMyyyy
        val format = SimpleDateFormat("ddMMyyyy", Locale.getDefault())
        val deadline = format.parse(dueDate) ?: return null
        val today = Calendar.getInstance()
        today.set(Calendar.HOUR_OF_DAY, 0)
        today.set(Calendar.MINUTE, 0)
        today.set(Calendar.SECOND, 0)
        today.set(Calendar.MILLISECOND, 0)
        val deadlineCal = Calendar.getInstance().apply {
            time = deadline
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diff = deadlineCal.timeInMillis - today.timeInMillis
        (diff / (24 * 60 * 60 * 1000)).toInt()
    } catch (e: Exception) {
        null
    }
}

fun getWorkCardColor(work: WorkItem, defaultColor: Color): Color {
    if (work.status) return defaultColor

    val days = getDaysUntilDeadline(work.dueDate)
    return when {
        days == null -> defaultColor
        days < 0 -> Color(0xFFE53935).copy(alpha = 0.15f)
        days == 0 -> Color(0xFFFF6B35).copy(alpha = 0.15f)
        days <= 3 -> Color(0xFFFFA500).copy(alpha = 0.15f)
        days <= 7 -> Color(0xFFFFD700).copy(alpha = 0.15f)
        else -> Color(0xFF4CAF50).copy(alpha = 0.12f)
    }
}