package com.example.opios.presentation.marks

import com.example.opios.domain.model.DetailItem
import com.example.opios.domain.model.Semester
import com.example.opios.domain.model.Subject

val mockSemesters = listOf(
    Semester(
        key = "spring2025",
        label = "Весна 2025 (демо)",
        subjects = listOf(
            // Незавершённые предметы (grade = "")
            Subject(
                id = 1,
                name = "Математика",
                examType = "Экзамен",
                grade = "",
                teacher = "Иванов И.И.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "10", "2025-06-15", maxScore = 50),
                    DetailItem("Лабораторная №1", "Лабораторная", "15", "2025-04-10", maxScore = 20),
                    DetailItem("Лабораторная №2", "Лабораторная", "", "2025-05-05", maxScore = 20),
                    DetailItem("Контрольная работа", "Контрольная", "", "2025-03-20", maxScore = 35)
                )
            ),
            Subject(
                id = 2,
                name = "Физика",
                examType = "Экзамен",
                grade = "",
                teacher = "Петров П.П.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "17", "2025-06-20", maxScore = 50),
                    DetailItem("Лабораторная №1", "Лабораторная", "17", "2025-05-01", maxScore = 20),
                    DetailItem("Лабораторная №2", "Лабораторная", "17", "2025-05-25", maxScore = 20),
                    DetailItem("Коллоквиум", "Коллоквиум", "17", "2025-04-10", maxScore = 20)
                )
            ),
            Subject(
                id = 3,
                name = "Программирование",
                examType = "Экзамен",
                grade = "",
                teacher = "Сидоров С.С.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "18", "2025-06-18", maxScore = 50),
                    DetailItem("Курсовая работа", "Курсовая", "19", "2025-05-30", maxScore = 30),
                    DetailItem("Лабораторная №1", "Лабораторная", "18", "2025-04-20", maxScore = 20),
                    DetailItem("Лабораторная №2", "Лабораторная", "19", "2025-05-10", maxScore = 20)
                )
            ),
            Subject(
                id = 4,
                name = "Английский язык",
                examType = "Зачёт",
                grade = "",
                teacher = "Попова А.А.",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "20", "2025-06-10", maxScore = 50),
                    DetailItem("Тест №1", "Тест", "21", "2025-04-05", maxScore = 30),
                    DetailItem("Тест №2", "Тест", "21", "2025-05-12", maxScore = 30),
                    DetailItem("Устный ответ", "Устный", "21", "2025-05-28", maxScore = 20)
                )
            ),
            Subject(
                id = 5,
                name = "Креативные технологии",
                examType = "Зачёт",
                grade = "",
                teacher = "Козлов К.К.",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "23", "2025-06-18", maxScore = 50),
                    DetailItem("Проект", "Курсовая", "23", "2025-05-30", maxScore = 30),
                    DetailItem("Презентация", "Защита", "24", "2025-05-10", maxScore = 25),
                    DetailItem("Эссе", "Реферат", "23", "2025-04-20", maxScore = 30)
                )
            )
        )
    ),
    Semester(
        key = "autumn2024",
        label = "Осень 2024 (завершённые)",
        subjects = listOf(
            Subject(
                id = 101,
                name = "Алгебра и геометрия",
                examType = "Экзамен",
                grade = "2",
                teacher = "Смирнов С.С.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "50", "2024-12-20", maxScore = 50),
                    DetailItem("Коллоквиум №1", "Коллоквиум", "15", "2024-10-10", maxScore = 20),
                    DetailItem("Коллоквиум №2", "Коллоквиум", "20", "2024-11-15", maxScore = 20),
                    DetailItem("Домашнее задание", "ДЗ", "33", "2024-12-01", maxScore = 35)
                )
            ),
            Subject(
                id = 102,
                name = "Дискретная математика",
                examType = "Экзамен",
                grade = "3",
                teacher = "Васильев В.В.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "68", "2024-12-22", maxScore = 50),
                    DetailItem("Контрольная работа", "Контрольная", "40", "2024-11-20", maxScore = 35),
                    DetailItem("Лабораторная работа №1", "Лабораторная", "30", "2024-10-25", maxScore = 20),
                    DetailItem("Лабораторная работа №2", "Лабораторная", "22", "2024-12-05", maxScore = 20)
                )
            ),
            Subject(
                id = 103,
                name = "Введение в специальность",
                examType = "Зачёт",
                grade = "Зачтено",
                teacher = "Фёдорова Ф.Ф.",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "Зачтено", "2024-12-18", maxScore = 50),
                    DetailItem("Реферат", "Реферат", "45", "2024-11-10", maxScore = 30)
                )
            ),
            Subject(
                id = 104,
                name = "Математический анализ",
                examType = "Экзамен",
                grade = "4",
                teacher = "Сергеев С.С.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "71", "2024-06-10", maxScore = 50),
                    DetailItem("Контрольная работа №1", "Контрольная", "25", "2024-04-15", maxScore = 35),
                    DetailItem("Контрольная работа №2", "Контрольная", "28", "2024-05-20", maxScore = 35),
                    DetailItem("Лабораторная работа", "Лабораторная", "18", "2024-05-30", maxScore = 20)
                )
            ),
            Subject(
                id = 105,
                name = "Физика (общая)",
                examType = "Экзамен",
                grade = "5",
                teacher = "Андреев А.А.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "92", "2024-06-15", maxScore = 50),
                    DetailItem("Лабораторная работа №1", "Лабораторная", "35", "2024-04-20", maxScore = 20),
                    DetailItem("Лабораторная работа №2", "Лабораторная", "28", "2024-05-10", maxScore = 20),
                    DetailItem("Коллоквиум", "Коллоквиум", "20", "2024-05-25", maxScore = 20)
                )
            ),
            Subject(
                id = 106,
                name = "Иностранный язык (английский)",
                examType = "Зачёт",
                grade = "5А",
                teacher = "Борисова Б.Б.",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "85", "2024-06-01", maxScore = 50),
                    DetailItem("Тест №1", "Тест", "30", "2024-04-10", maxScore = 30),
                    DetailItem("Тест №2", "Тест", "35", "2024-05-15", maxScore = 30),
                    DetailItem("Устный ответ", "Устный", "20", "2024-05-28", maxScore = 20)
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
                name = "Экономика",
                examType = "Экзамен",
                grade = "4",
                teacher = "Сергеев С.С.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "71", "2024-06-10", maxScore = 50),
                    DetailItem("Курсовая", "Курсовая", "25", "2024-05-01", maxScore = 30)
                )
            ),
            Subject(
                id = 202,
                name = "Психология",
                examType = "Экзамен",
                grade = "5А",
                teacher = "Андреева А.А.",
                details = listOf(
                    DetailItem("Экзамен", "Экзамен", "83", "2024-06-15", maxScore = 50),
                    DetailItem("Курсовая", "Курсовая", "30", "2024-05-20", maxScore = 30)
                )
            ),
            Subject(
                id = 203,
                name = "История",
                examType = "Зачёт",
                grade = "Зачтено",
                teacher = "Фёдорова Ф.Ф.",
                details = listOf(
                    DetailItem("Зачёт", "Зачёт", "Зачтено", "2024-12-18", maxScore = 50),
                    DetailItem("Реферат", "Реферат", "45", "2024-11-10", maxScore = 30)
                )
            )
        )
    )
)