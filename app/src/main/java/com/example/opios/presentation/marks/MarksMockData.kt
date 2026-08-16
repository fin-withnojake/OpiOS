package com.example.opios.presentation.marks

import com.example.opios.domain.model.DetailItem
import com.example.opios.domain.model.Semester
import com.example.opios.domain.model.Subject

val mockSemesters = listOf(
    Semester(
        key = "spring2025",
        label = "Весна 2025",
        subjects = listOf(
            Subject(
                id = 1,
                name = "Математика",
                examType = "Экзамен",
                grade = "54",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "54", "2025-06-15"),
                    DetailItem("Лабораторная №1", "Лабораторная", "20", "2025-04-10"),
                    DetailItem("Лабораторная №2", "Лабораторная", "25", "2025-05-05"),
                    DetailItem("Контрольная работа", "Контрольная", "35", "2025-03-20")
                )
            ),
            Subject(
                id = 2,
                name = "Учебно-исследовательская работа студента",
                examType = "Зачёт",
                grade = "38.5",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "38.5", "2025-06-20"),
                    DetailItem("Промежуточный отчёт", "Отчёт", "15", "2025-05-01"),
                    DetailItem("Презентация", "Защита", "23.5", "2025-05-25")
                )
            ),
            Subject(
                id = 3,
                name = "Физическая культура",
                examType = "Зачёт",
                grade = "75",
                teacher = "zaloopkin",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "75", "2025-06-01"),
                    DetailItem("Нормативы", "Тест", "40", "2025-04-15"),
                    DetailItem("Теория", "Тест", "35", "2025-05-20")
                )
            ),
            Subject(
                id = 4,
                name = "Иностранный язык в профессиональной деятельности",
                examType = "Зачёт",
                grade = "76",
                teacher = "popkin",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "76", "2025-06-10"),
                    DetailItem("Лексический тест", "Тест", "30", "2025-04-05"),
                    DetailItem("Грамматический тест", "Тест", "25", "2025-05-12"),
                    DetailItem("Устное выступление", "Доклад", "21", "2025-05-28")
                )
            ),
            Subject(
                id = 5,
                name = "Креативные технологии",
                examType = "Экзамен",
                grade = "5А",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "5А", "2025-06-18"),
                    DetailItem("Проект", "Курсовая", "45", "2025-05-30"),
                    DetailItem("Презентация", "Защита", "30", "2025-05-10"),
                    DetailItem("Эссе", "Реферат", "16", "2025-04-20")
                )
            )
        )
    ),
    Semester(
        key = "autumn2024",
        label = "Осень 2024",
        subjects = listOf(
            Subject(
                id = 101,
                name = "Алгебра и геометрия",
                examType = "Экзамен",
                grade = "68",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "68", "2024-12-20"),
                    DetailItem("Коллоквиум №1", "Коллоквиум", "15", "2024-10-10"),
                    DetailItem("Коллоквиум №2", "Коллоквиум", "20", "2024-11-15"),
                    DetailItem("Домашнее задание", "ДЗ", "33", "2024-12-01")
                )
            ),
            Subject(
                id = 102,
                name = "Дискретная математика",
                examType = "Экзамен",
                grade = "92",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "92", "2024-12-22"),
                    DetailItem("Контрольная работа", "Контрольная", "40", "2024-11-20"),
                    DetailItem("Лабораторная работа №1", "Лабораторная", "30", "2024-10-25"),
                    DetailItem("Лабораторная работа №2", "Лабораторная", "22", "2024-12-05")
                )
            ),
            Subject(
                id = 103,
                name = "Введение в специальность",
                examType = "Зачёт",
                grade = "Зачтено",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "Зачтено", "2024-12-18"),
                    DetailItem("Реферат", "Реферат", "45", "2024-11-10")
                )
            )
        )
    ),
    Semester(
        key = "spring2024",
        label = "Весна 2024",
        subjects = listOf(
            Subject(
                id = 201,
                name = "Математический анализ",
                examType = "Экзамен",
                grade = "71",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "71", "2024-06-10"),
                    DetailItem("Контрольная работа №1", "Контрольная", "25", "2024-04-15"),
                    DetailItem("Контрольная работа №2", "Контрольная", "28", "2024-05-20"),
                    DetailItem("Лабораторная работа", "Лабораторная", "18", "2024-05-30")
                )
            ),
            Subject(
                id = 202,
                name = "Физика (общая)",
                examType = "Экзамен",
                grade = "83",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "83", "2024-06-15"),
                    DetailItem("Лабораторная работа №1", "Лабораторная", "35", "2024-04-20"),
                    DetailItem("Лабораторная работа №2", "Лабораторная", "28", "2024-05-10"),
                    DetailItem("Коллоквиум", "Коллоквиум", "20", "2024-05-25")
                )
            ),
            Subject(
                id = 203,
                name = "Иностранный язык (английский)",
                examType = "Зачёт",
                grade = "85",
                teacher = "poopkin",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "85", "2024-06-01"),
                    DetailItem("Тест №1", "Тест", "30", "2024-04-10"),
                    DetailItem("Тест №2", "Тест", "35", "2024-05-15"),
                    DetailItem("Устный ответ", "Устный", "20", "2024-05-28")
                )
            )
        )
    )
)