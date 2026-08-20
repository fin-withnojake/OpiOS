package com.example.opios.data.mapper

import com.example.opios.data.local.entity.ScheduleEntryEntity
import com.example.opios.presentation.schedule.ScheduleDay
import com.example.opios.presentation.schedule.ScheduleLesson
import java.text.SimpleDateFormat
import java.util.*

// Вспомогательные функции для преобразования времени
fun timeStringToMinutes(time: String): Int {
    val parts = time.split(":")
    return parts[0].toInt() * 60 + parts[1].toInt()
}

fun minutesToTimeString(minutes: Int): String {
    val hours = minutes / 60
    val mins = minutes % 60
    return String.format("%02d:%02d", hours, mins)
}

fun parseDateToCalendar(dateStr: String): Calendar {
    val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    return Calendar.getInstance().apply {
        time = format.parse(dateStr) ?: Date()
    }
}

fun formatDateToString(calendar: Calendar): String {
    val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    return format.format(calendar.time)
}

// Маппинг одной записи расписания в ScheduleLesson
fun ScheduleEntryEntity.toDomain(): ScheduleLesson {
    return ScheduleLesson(
        time = "$timeStart – $timeEnd",
        subject = subject,
        type = lessonType,
        teacher = teacherName ?: "",
        room = room ?: "",
        online = onlineLink != null,
        link = onlineLink,
        startMinutes = timeStringToMinutes(timeStart),
        endMinutes = timeStringToMinutes(timeEnd)
    )
}

// Маппинг списка записей в список ScheduleDay (с группировкой по дате)
fun List<ScheduleEntryEntity>.toDomainDays(): List<ScheduleDay> {
    val grouped = this.groupBy { it.date }
    return grouped.map { (dateStr, entries) ->
        val calendar = parseDateToCalendar(dateStr)
        val dateString = formatDateToString(calendar) // или можно использовать более красивый формат, но оставим как есть
        // Для красивого отображения дня недели можно использовать SimpleDateFormat с шаблоном "EEEE, d MMMM"
        val displayDate = SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(calendar.time)
        ScheduleDay(
            date = calendar,
            dateString = displayDate,
            lessons = entries.map { it.toDomain() }.sortedBy { it.startMinutes }
        )
    }.sortedBy { parseDateToCalendar(it.dateString).timeInMillis }
}