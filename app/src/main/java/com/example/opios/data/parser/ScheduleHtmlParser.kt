package com.example.opios.data.parser

import android.util.Log
import com.example.opios.data.local.entity.ScheduleEntryEntity
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

private const val TAG = "ScheduleHtmlParser"

object ScheduleHtmlParser {

    fun parse(html: String, groupId: Int): List<ScheduleEntryEntity> {
        Log.d(TAG, "parse() called, HTML length: ${html.length}")
        // Если HTML очень короткий, возможно, он повреждён
        if (html.length < 1000) {
            Log.w(TAG, "HTML too short, might be invalid")
            return emptyList()
        }

        val doc = Jsoup.parse(html)
        Log.d(TAG, "Parsed document, title: ${doc.title()}")

        // Ищем все блоки panel-schedule
        val panels = doc.select("div.panel-schedule")
        Log.d(TAG, "Found ${panels.size} panel-schedule blocks")

        if (panels.isEmpty()) {
            // Попробуем найти другие возможные контейнеры
            val possibleContainers = doc.select(".panel-schedule, .schedule-day, .day-schedule")
            Log.w(TAG, "Alternative containers found: ${possibleContainers.size}")
            if (possibleContainers.isNotEmpty()) {
                // Пробуем использовать их
                return parseCustomContainers(possibleContainers, groupId)
            }
            // Также проверим, есть ли вообще какие-то таблицы
            val tables = doc.select("table")
            Log.w(TAG, "Tables found: ${tables.size}")
            return emptyList()
        }

        // Первые два блока — заголовки, пропускаем их
        val dayPanels = if (panels.size > 2) panels.subList(2, panels.size) else emptyList()
        Log.d(TAG, "Processing ${dayPanels.size} day panels")

        val result = mutableListOf<ScheduleEntryEntity>()
        for (dayPanel in dayPanels) {
            val lessons = parseDay(dayPanel, groupId)
            result.addAll(lessons)
        }

        Log.d(TAG, "Parsed ${result.size} lessons total")
        return result
    }

    private fun parseCustomContainers(containers: List<Element>, groupId: Int): List<ScheduleEntryEntity> {
        // Заглушка: просто возвращаем пустой список, но можно реализовать парсинг альтернативной структуры
        Log.w(TAG, "Custom containers parsing not implemented")
        return emptyList()
    }

    private fun parseDay(dayPanel: Element, groupId: Int): List<ScheduleEntryEntity> {
        val header = dayPanel.select("div.panel-heading").first()?.text()?.trim() ?: return emptyList()
        Log.d(TAG, "Parsing day: $header")

        val dateParts = header.split(" ").firstOrNull()?.split(".") ?: return emptyList()
        if (dateParts.size != 3) {
            Log.w(TAG, "Invalid date format in header: $header")
            return emptyList()
        }

        val day = dateParts[0].toIntOrNull() ?: return emptyList()
        val month = dateParts[1].toIntOrNull() ?: return emptyList()
        val year = dateParts[2].toIntOrNull() ?: return emptyList()

        val calendar = Calendar.getInstance().apply {
            set(year, month - 1, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(calendar.time)

        if (dayPanel.hasClass("panel-nonexist")) {
            Log.d(TAG, "Day $dateStr has no lessons")
            return emptyList()
        }

        val rows = dayPanel.select("div.rTableRow")
        if (rows.isEmpty()) {
            Log.d(TAG, "Day $dateStr has no rTableRow elements")
            return emptyList()
        }

        val lessons = mutableListOf<ScheduleEntryEntity>()

        for (row in rows) {
            val cells = row.children().filter { it.tagName() == "div" }
            if (cells.size < 5) {
                Log.w(TAG, "Row has less than 5 divs, skipping: ${row.html()}")
                continue
            }

            // Номер пары
            val pairNumber = cells[0].text().trim().toIntOrNull()

            // Время
            val timeText = cells[1].text().trim()
            var timeStart = ""
            var timeEnd = ""
            if (timeText.isNotEmpty()) {
                val parts = timeText.split(Regex("[\\s-]+"))
                if (parts.size >= 2) {
                    timeStart = parts[0].replace(".", ":")
                    timeEnd = parts[1].replace(".", ":")
                } else {
                    timeStart = parts[0].replace(".", ":")
                }
            }

            // Предмет и преподаватель
            val subjectCell = cells[2]
            val subject = subjectCell.select("b").first()?.text()?.trim() ?: ""
            val teacherSpan = subjectCell.select("span.cyan-text").first()
            val teacherName = teacherSpan?.text()?.trim()?.takeIf { it.isNotEmpty() }
            val warning = subjectCell.ownText().trim().takeIf { it.isNotEmpty() }

            // Тип, подгруппа, спецификация
            val thirdHtml = cells[3].html()
            val thirdLines = thirdHtml.split("<br>").map { it.trim() }.filter { it.isNotEmpty() }
            val lessonType = thirdLines.getOrNull(0) ?: ""
            val subgroupRaw = thirdLines.getOrNull(1) ?: ""
            val spec = thirdLines.getOrNull(2) ?: ""
            val other = thirdLines.getOrNull(3) ?: ""

            val subgroup = if (subgroupRaw.isNotEmpty()) {
                resolveSubgroup(subgroupRaw, calendar)
            } else null

            // Аудитория
            val roomCell = cells[4]
            val roomText = roomCell.text().trim()
            val room = roomText.takeIf { it.isNotEmpty() }
            val buildingLink = roomCell.select("a").first()
            val building = buildingLink?.text()?.trim()?.takeIf { it.isNotEmpty() }

            val entry = ScheduleEntryEntity(
                groupId = groupId,
                date = dateStr,
                timeStart = timeStart,
                timeEnd = timeEnd,
                subject = subject,
                lessonType = lessonType,
                teacherId = null,
                teacherName = teacherName,
                room = room,
                onlineLink = null,
            )
            lessons.add(entry)
        }

        Log.d(TAG, "Parsed ${lessons.size} lessons for $dateStr")
        return lessons
    }

    private fun resolveSubgroup(input: String, date: Calendar): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        val simpleGroups = mapOf(
            "1" to "1", "2" to "2", "3" to "3", "4" to "4", "5" to "5",
            "I" to "1", "II" to "2", "III" to "3", "IV" to "4", "V" to "5"
        )
        if (trimmed in simpleGroups) return simpleGroups[trimmed]

        val slashRegex = Regex("""(\w+)/(\w+)""")
        val match = slashRegex.find(trimmed)
        if (match != null) {
            val left = match.groupValues[1]
            val right = match.groupValues[2]
            val leftNum = left.toIntOrNull()
            val rightNum = right.toIntOrNull()
            if (leftNum != null && rightNum != null) {
                val weekOfYear = date.get(Calendar.WEEK_OF_YEAR)
                val isEven = weekOfYear % 2 == 0
                return if (isEven) rightNum.toString() else leftNum.toString()
            }
            val leftSimple = simpleGroups[left] ?: left
            val rightSimple = simpleGroups[right] ?: right
            val leftNum2 = leftSimple.toIntOrNull()
            val rightNum2 = rightSimple.toIntOrNull()
            if (leftNum2 != null && rightNum2 != null) {
                val weekOfYear = date.get(Calendar.WEEK_OF_YEAR)
                val isEven = weekOfYear % 2 == 0
                return if (isEven) rightNum2.toString() else leftNum2.toString()
            }
        }

        return if (trimmed.equals("сборная", ignoreCase = true)) "сборная" else null
    }

    // Дополнительный метод для парсинга из файла (для отладки)
    fun parseFile(file: File, groupId: Int): List<ScheduleEntryEntity> {
        val html = file.readText()
        return parse(html, groupId)
    }
}