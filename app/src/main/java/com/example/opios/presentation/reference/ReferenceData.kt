package com.example.opios.presentation.reference

import androidx.compose.ui.graphics.vector.ImageVector
import java.util.*

data class WorkItem(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var subject: String,
    var dueDate: String? = null,
    var status: Boolean = false,
    var fileUrl: String? = null,
    var description: String? = null,
    var isArchived: Boolean = false
)

data class LinkItem(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var url: String,
    var subject: String,
    var tag: String,
    var isDefault: Boolean = false
)

data class ReferenceSection(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val description: String
)

data class CourseItem(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var subject: String,
    var url: String,
    var progress: Int // 0..100
)

object ReferenceMockData {
    private val works = listOf(
        WorkItem(
            title = "Курсовая",
            subject = "Математика",
            dueDate = "07-08-2026",
            status = false,
            fileUrl = "https://drive.google.com/file/d/1"
        ),
        WorkItem(
            title = "Курсовая",
            subject = "Математика",
            dueDate = "20-10-2026",
            status = false,
            fileUrl = "https://drive.google.com/file/d/1"
        ),
        WorkItem(
            title = "Лабораторная №3",
            subject = "Физика",
            dueDate = "24-08-2026",
            status = true,
            fileUrl = "https://drive.google.com/file/d/2"
        ),
        WorkItem(
            title = "Реферат",
            subject = "История",
            dueDate = "17-08-2026",
            status = true,
            fileUrl = "https://drive.google.com/file/d/3"
        ),
        WorkItem(
            title = "Курсовая",
            subject = "Физика",
            dueDate = "20-08-2026",
            status = false,
            fileUrl = "https://drive.google.com/file/d/4"
        ),
        // Архивные работы
        WorkItem(
            title = "Курсовая",
            subject = "Математика",
            dueDate = "15-12-2025",
            status = true,
            fileUrl = "https://drive.google.com/file/d/5",
            isArchived = true
        ),
        WorkItem(
            title = "Лабораторная №2",
            subject = "Физика",
            dueDate = "30-11-2025",
            status = true,
            fileUrl = "https://drive.google.com/file/d/6",
            isArchived = true
        ),
        WorkItem(
            title = "Реферат",
            subject = "История",
            dueDate = "20-12-2025",
            status = true,
            fileUrl = "https://drive.google.com/file/d/7",
            isArchived = true
        )
    )

    private val links = listOf(
        // Системные
        LinkItem(
            name = "первашам!",
            url = "https://petrsu.ru/page/students/freshman\n",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            name = "ЦПО ПетрГУ",
            url = "https://student.petrsu.ru/?ysclid=mt1on8t88170003309",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            name = "Бот ЦПО ПетрГУ",
            url = "https://t.me/StudentPetrsuBot?ysclid=mt1onuxdk6178599686",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            name = "ИАИС ПетрГУ",
            url = "https://petrsu.ru/page/science/informatization/portal-iias?ysclid=mt1ooddkz4983271198",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            name = "Moodle ПетрГУ",
            url = "https://moodle2.petrsu.ru/",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            name = "Образовательный портал ПетрГУ",
            url = "https://edu.petrsu.ru/?ysclid=mt1op2lapn341180735",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            name = "Электронная библиотека ПетрГУ",
            url = "https://elibrary.petrsu.ru/?ysclid=mt1opngdyi224870171",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        // Пользовательские
        LinkItem(
            name = "ГОСТ 7.32-2001",
            url = "https://gost.ru/7.32",
            subject = "Общее",
            tag = "ГОСТ"
        ),
        LinkItem(
            name = "Coursera — Машинное обучение",
            url = "https://coursera.org/ml",
            subject = "Искусственный интеллект",
            tag = "Курс"
        ),
        LinkItem(
            name = "Учебник по физике (PDF)",
            url = "https://example.com/physics.pdf",
            subject = "Физика",
            tag = "Учебник"
        )
    )

    private val courses = listOf(
        CourseItem(
            title = "Python для анализа данных",
            subject = "Программирование",
            url = "https://stepik.org/course/123",
            progress = 45
        ),
        CourseItem(
            title = "Математика для IT",
            subject = "Математика",
            url = "https://coursera.org/course/math",
            progress = 80
        ),
        CourseItem(
            title = "Базы данных (SQL)",
            subject = "Базы данных",
            url = "https://moodle.petrsu.ru/course/view.php?id=456",
            progress = 20
        )
    )

    fun getWorks(): List<WorkItem> = works
    fun getLinks(): List<LinkItem> = links
    fun getCourses(): List<CourseItem> = courses

    fun getSubjects(): List<String> {
        val all = works.map { it.subject } + links.map { it.subject }
        val distinct = all.distinct().toMutableList()
        distinct.sort()
        distinct.remove("Общее")
        distinct.add(0, "Общее")
        return distinct
    }

    fun getWorkTypes(): List<String> = listOf(
        "Курсовая работа",
        "Лабораторная работа",
        "Реферат",
        "Конспект",
        "Отчёт",
        "Другое"
    )
}