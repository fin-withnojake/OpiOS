package com.example.opios.presentation.schedule

import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random   // обязательный импорт для Random.nextInt/nextBoolean

object ScheduleMockData {
    private val subjects = listOf(
        "Математический анализ",
        "Физика",
        "Иностранный язык",
        "Программирование",
        "Дискретная математика",
        "Базы данных",
        "Web-технологии",
        "Креативные технологии",
        "Физическая культура"
    )

    private val types = listOf("Лекция", "Практика", "Семинар", "Лабораторная", "Физкультура")

    private val teachers = listOf(
        "Смирнов А.И.",
        "Петрова Е.В.",
        "Иванова О.Н.",
        "Козлов Д.М.",
        "Соколова И.В.",
        "Новиков А.А.",
        "Морозов С.В.",
        "Поляков Т.Я.",
        "Тимофеева Ю.А."
    )
    private val rooms = listOf("301", "205 (лаб)", "110", "401 (комп.)", "212", "305", "410 (комп.)", "1224", "Малый зал")
    private val timeSlots = listOf(
        "09:00 – 10:30" to (9*60 to 10*60+30),
        "10:40 – 12:10" to (10*60+40 to 12*60+10),
        "12:20 – 13:50" to (12*60+20 to 13*60+50),
        "14:00 – 15:30" to (14*60 to 15*60+30),
        "15:40 – 17:10" to (15*60+40 to 17*60+10),
        "17:20 – 18:50" to (17*60+20 to 18*60+50)
    )

    private val dateFormatter = SimpleDateFormat("EEEE, d MMMM", Locale("ru"))

    fun generateDays(daysForward: Int = 30): List<ScheduleDay> {
        val calendar = Calendar.getInstance()
        val today = calendar.clone() as Calendar
        clearTime(today)
        val result = mutableListOf<ScheduleDay>()

        for (offset in 0 until daysForward) {
            val date = today.clone() as Calendar
            date.add(Calendar.DAY_OF_YEAR, offset)
            val dayOfWeek = date.get(Calendar.DAY_OF_WEEK)
            val isWeekend = (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY)

            val lessons = if (!isWeekend) {
                val count = Random.nextInt(3, 5)
                val usedIndices = mutableSetOf<Int>()
                val availableSlots = (0 until timeSlots.size).shuffled().take(count).sorted()

                availableSlots.mapNotNull { slotIdx ->
                    var subjIdx = Random.nextInt(subjects.size)
                    var attempts = 0
                    while (usedIndices.contains(subjIdx) && attempts < 20) {
                        subjIdx = Random.nextInt(subjects.size)
                        attempts++
                    }
                    usedIndices.add(subjIdx)
                    val (time, minutes) = timeSlots[slotIdx]
                    val (startMin, endMin) = minutes
                    val typeIdx = Random.nextInt(types.size)
                    val type = types[typeIdx]
                    val teacher = teachers[Random.nextInt(teachers.size)]
                    val room = rooms[Random.nextInt(rooms.size)]
                    val online = Random.nextBoolean()
                    val link = if (online) "https://example.com/link/${UUID.randomUUID()}" else null

                    ScheduleLesson(
                        time = time,
                        subject = subjects[subjIdx],
                        type = type,
                        teacher = teacher,
                        room = room,
                        online = online,
                        link = link,
                        startMinutes = startMin,
                        endMinutes = endMin
                    )
                }.sortedBy { it.startMinutes }
            } else {
                emptyList()
            }

            result.add(
                ScheduleDay(
                    date = date,
                    dateString = dateFormatter.format(date.time),
                    lessons = lessons
                )
            )
        }
        return result
    }

    private fun clearTime(calendar: Calendar) {
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
    }
}

data class ScheduleDay(
    val date: Calendar,
    val dateString: String,
    val lessons: List<ScheduleLesson>
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ScheduleDay
        return date.timeInMillis == other.date.timeInMillis
    }

    override fun hashCode(): Int = date.timeInMillis.hashCode()
}

data class ScheduleLesson(
    val time: String,
    val subject: String,
    val type: String,
    val teacher: String,
    val room: String,
    val online: Boolean,
    val link: String?,
    val startMinutes: Int,
    val endMinutes: Int
)

data class SearchResult(
    val lesson: ScheduleLesson,
    val date: Calendar
)