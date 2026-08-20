package com.example.opios.presentation.schedule.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.opios.presentation.common.theme.AppDimens
import com.example.opios.presentation.schedule.ScheduleDay
import com.example.opios.presentation.schedule.utils.clearTime
import com.example.opios.presentation.schedule.utils.pluralPairs
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DaySection(day: ScheduleDay) {
    val today = Calendar.getInstance()
    clearTime(today)
    val isToday = day.date.timeInMillis == today.timeInMillis

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = AppDimens.paddingLarge, vertical = AppDimens.paddingLarge)
    ) {
        val dayLabel = if (isToday) {
            val datePart = "Сегодня, ${SimpleDateFormat("d MMMM", Locale("ru")).format(day.date.time)}"
            if (day.lessons.isNotEmpty()) "$datePart • ${pluralPairs(day.lessons.size)}" else datePart
        } else {
            if (day.lessons.isNotEmpty()) "${day.dateString} • ${pluralPairs(day.lessons.size)}" else day.dateString
        }.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString()
        }

        Text(
            text = dayLabel,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = AppDimens.paddingMedium)
        )

        if (day.lessons.isEmpty()) {
            Text(
                text = "В этот день пар нет",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            day.lessons.forEachIndexed { index, lesson ->
                LessonCard(lesson, isToday)

                if (index < day.lessons.lastIndex) {
                    val next = day.lessons[index + 1]
                    val breakMinutes = next.startMinutes - lesson.endMinutes
                    if (breakMinutes > 60) {
                        BreakIndicator(lesson.endMinutes, next.startMinutes)
                    }
                }
            }
        }
    }
}