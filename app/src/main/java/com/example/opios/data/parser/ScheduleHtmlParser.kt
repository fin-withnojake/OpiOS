package com.example.opios.data.parser

import android.util.Log
/**import com.example.opios.data.local.entity.ScheduleEntryEntity
import org.jsoup.Jsoup
import java.util.*

class ScheduleHtmlParser {

    companion object {
        private const val TAG = "ScheduleHtmlParser"
    }

    fun parseHtml(html: String, groupId: Int): List<ScheduleEntryEntity> {
        val doc = Jsoup.parse(html)
        return parseScheduleFromHtml(doc, groupId)
    }

    private fun parseScheduleFromHtml(doc: org.jsoup.nodes.Document, groupId: Int): List<ScheduleEntryEntity> {
        Log.d(TAG, "HTML length: ${doc.html().length}")

        // Ищем все панели с классом panel-schedule (они есть у всех дней, даже пустых)
        val dayPanels = doc.select("div.panel-schedule")
        Log.d(TAG, "Found ${dayPanels.size} day panels")

        if (dayPanels.isEmpty()) {
            // На случай, если структура изменилась – поищем альтернативные классы
            val existPanels = doc.select("div.panel-exist, div.panel-nonexist")
            Log.d(TAG, "Found ${existPanels.size} panels with exist/nonexist")
            if (existPanels.isNotEmpty()) {
                return parsePanels(existPanels, groupId)
            }
            return emptyList()
        }

        return parsePanels(dayPanels, groupId)
    }

    private fun parsePanels(panels: org.jsoup.select.Elements, groupId: Int): List<ScheduleEntryEntity> {
        val entries = mutableListOf<ScheduleEntryEntity>()

        for (panel in panels) {
            // Пропускаем панели, у которых нет занятий (panel-nonexist)
            if (panel.hasClass("panel-nonexist")) continue

            val heading = panel.selectFirst("div.panel-heading") ?: continue
            val headerText = heading.text().trim()
            val dateParts = extractDateAndDay(headerText) ?: continue
            val (dateStr, _) = dateParts
            val formattedDate = convertToRoomDate(dateStr) ?: continue

            val body = panel.selectFirst("div.panel-body") ?: continue
            val rows = body.select("div.rTableRow")
            if (rows.isEmpty()) continue

            for (row in rows) {
                val cells = row.select("div.rTableCell")
                if (cells.size < 5) continue

                // ---- Извлекаем время ----
                val timeCell = cells[1]
                val timeHtml = timeCell.html().trim()
                val timeParts = timeHtml.split("<br>").map { it.trim() }
                val startTime = timeParts.getOrElse(0) { "" }
                val endTime = timeParts.getOrElse(1) { "" }
                if (startTime.isBlank() || endTime.isBlank()) continue

                // ---- Предмет и преподаватель ----
                val subjectCell = cells[2]
                val subject = subjectCell.select("b").first()?.text()?.trim() ?: ""
                val teacherSpan = subjectCell.select("span.cyan-text").first()
                val teacher = teacherSpan?.text()?.trim() ?: ""

                // ---- Тип занятия и подразделение ----
                val typeCell = cells[3]
                val typeHtml = typeCell.html().trim()
                val typeLines = typeHtml.split("<br>").map { it.trim() }
                val lessonTypeRaw = typeLines.getOrElse(0) { "" }
                // Подразделение может быть на 3-й строке (индекс 2), но не обязательно, пока не используем
                // Для типа используем первую строку
                val cleanedType = extractLessonType(lessonTypeRaw)

                // ---- Аудитория и корпус ----
                val roomCell = cells[4]
                val roomText = roomCell.text().trim()
                // Если есть ссылка на корпус, она входит в текст, но мы пока берём весь текст
                // Можно попробовать отделить аудиторию от корпуса, если нужно
                val room = roomText

                val online = lessonTypeRaw.contains("дистант", ignoreCase = true) ||
                        subject.contains("дистант", ignoreCase = true)

                val entity = ScheduleEntryEntity(
                    groupId = groupId,
                    date = formattedDate,
                    timeStart = startTime,
                    timeEnd = endTime,
                    subject = subject,
                    lessonType = cleanedType,
                    teacherName = teacher,
                    room = room,
                    onlineLink = if (online) "online" else null
                )
                entries.add(entity)
            }
        }

        Log.d(TAG, "Total entries parsed: ${entries.size}")
        return entries
    }

    // Извлекает дату из заголовка, например "14.09 ПОНЕДЕЛЬНИК"
    private fun extractDateAndDay(header: String): Pair<String, String>? {
        val regex = Regex("""(\d{1,2})\.(\d{2})""")
        val match = regex.find(header) ?: return null
        val day = match.groupValues[1].padStart(2, '0')
        val month = match.groupValues[2].padStart(2, '0')
        val year = Calendar.getInstance().get(Calendar.YEAR).toString()
        return Pair("$day.$month.$year", "")
    }

    // Преобразует "DD.MM.YYYY" в "DD-MM-YYYY" (формат, который вы используете в БД)
    private fun convertToRoomDate(dateStr: String): String? {
        try {
            val parts = dateStr.split(".")
            if (parts.size != 3) return null
            val day = parts[0].padStart(2, '0')
            val month = parts[1].padStart(2, '0')
            val year = parts[2]
            return "$day-$month-$year"
        } catch (e: Exception) {
            Log.e(TAG, "Error converting date: $dateStr", e)
            return null
        }
    }

    // Определяет тип занятия по ключевым словам
    private fun extractLessonType(raw: String): String {
        return when {
            raw.contains("Лек", ignoreCase = true) -> "Лекция"
            raw.contains("Практ", ignoreCase = true) -> "Практика"
            raw.contains("Сем", ignoreCase = true) -> "Семинар"
            raw.contains("Лаб", ignoreCase = true) -> "Лабораторная"
            raw.contains("Физ", ignoreCase = true) -> "Физкультура"
            raw.contains("дистант", ignoreCase = true) -> "Дистанционное"
            else -> raw.take(20)
        }
    }
}
        **/