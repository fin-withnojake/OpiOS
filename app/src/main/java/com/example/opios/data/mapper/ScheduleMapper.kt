package com.example.opios.data.mapper

import com.example.opios.data.local.entity.ScheduleEntryEntity
import com.example.opios.presentation.schedule.ScheduleDay
import com.example.opios.presentation.schedule.ScheduleLesson
import java.text.SimpleDateFormat
import java.util.*

fun timeStringToMinutes(time: String): Int {
    if (time.isBlank()) return 0
    val normalized = time.replace('.', ':')
    val parts = normalized.split(":")
    if (parts.size != 2) {
        return 0
    }
    return parts[0].toInt() * 60 + parts[1].toInt()
}

fun parseDateToCalendar(dateStr: String): Calendar {
    val format = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
    return Calendar.getInstance().apply {
        time = format.parse(dateStr) ?: Date()
    }
}

fun ScheduleEntryEntity.toDomain(): ScheduleLesson {
    return ScheduleLesson(
        time = if (timeStart.isNotBlank() && timeEnd.isNotBlank()) "$timeStart – $timeEnd" else "время не указано",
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

fun List<ScheduleEntryEntity>.toDomainDays(): List<ScheduleDay> {
    val grouped = this.groupBy { it.date }
    return grouped.map { (dateStr, entries) ->
        val calendar = parseDateToCalendar(dateStr)
        val displayDate = SimpleDateFormat("EEEE, d MMMM", Locale("ru")).format(calendar.time)
        ScheduleDay(
            date = calendar,
            dateString = displayDate,
            lessons = entries.map { it.toDomain() }.sortedBy { it.startMinutes }
        )
    }.sortedBy { it.date.timeInMillis } // ← сортировка по Calendar, не по строке
}