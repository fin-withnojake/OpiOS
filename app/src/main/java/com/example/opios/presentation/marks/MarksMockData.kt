package com.example.opios.presentation.marks

import com.example.opios.domain.model.DetailItem
import com.example.opios.domain.model.Semester
import com.example.opios.domain.model.Subject

val mockSemesters = listOf(
    // Семестр 1
    Semester(
        key = "semester_1",
        label = "Осень 2026",
        subjects = listOf(
            Subject(
                id = 1,
                name = "Введение в профессиональную деятельность",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 2,
                name = "Алгебра",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 3,
                name = "Математический анализ",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 4,
                name = "Элементарная математика",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 5,
                name = "Основы информатики",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 6,
                name = "Учебная практика по дисциплине \"Основы информатики\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 7,
                name = "Библиография",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 8,
                name = "История России",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 9,
                name = "Иностранный язык",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 10,
                name = "Основы российской государственности",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 11,
                name = "Физическая культура и спорт",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 2
    Semester(
        key = "semester_2",
        label = "Весна 2026",
        subjects = listOf(
            Subject(
                id = 12,
                name = "Алгебра",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 13,
                name = "Математический анализ",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 14,
                name = "Элементарная математика",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 15,
                name = "Возрастная анатомия, физиология и культура здоровья",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 16,
                name = "История образования и педагогической мысли",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 17,
                name = "Общая и социальная психология",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 18,
                name = "Русский язык и культура речи",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 19,
                name = "Учебная практика по дисциплине \"Основы информатики\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 20,
                name = "История России",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 21,
                name = "Иностранный язык",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 3
    Semester(
        key = "semester_3",
        label = "Осень 2027",
        subjects = listOf(
            Subject(
                id = 22,
                name = "Теория обучения",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 23,
                name = "Информатика и цифровые технологии",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 24,
                name = "Математический анализ",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 25,
                name = "Учебная проектно-технологическая практика \"Цифровые технологии в образовании\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 26,
                name = "Программирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 27,
                name = "Учебная практика \"Психологические основы профессиональной деятельности\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 28,
                name = "Возрастная психология",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 29,
                name = "Дискретная математика",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 30,
                name = "Учебная практика (научно-исследовательская работа)",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 31,
                name = "Методы исследовательской и проектной деятельности",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 32,
                name = "Учебная практика по дисциплине \"Элементарная математика\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 4
    Semester(
        key = "semester_4",
        label = "Весна 2027",
        subjects = listOf(
            Subject(
                id = 33,
                name = "Учебная проектно-технологическая практика \"Цифровые технологии в образовании\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 34,
                name = "Аналитическая геометрия",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 35,
                name = "Программирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 36,
                name = "Теория вероятностей и математическая статистика",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 37,
                name = "Учебная практика \"Психологические основы профессиональной деятельности\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 38,
                name = "Педагогическая психология",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 39,
                name = "Теория воспитания",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 40,
                name = "Математическая логика",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 41,
                name = "Учебная практика (научно-исследовательская работа)",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 42,
                name = "Базы данных",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 43,
                name = "Основы математической обработки информации",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 44,
                name = "Учебная практика по дисциплине \"Элементарная математика\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 5
    Semester(
        key = "semester_5",
        label = "Осень 2028",
        subjects = listOf(
            Subject(
                id = 45,
                name = "Нормативно-правовые основы профессиональной деятельности",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 46,
                name = "Архитектура компьютера",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 47,
                name = "Программирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 48,
                name = "Теория вероятностей и математическая статистика",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 49,
                name = "Основы медицинских знаний",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 50,
                name = "Геометрия",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 51,
                name = "Основы духовно-нравственного воспитания обучающихся",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 52,
                name = "Педагогическая риторика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 53,
                name = "Дифференциальные уравнения",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 54,
                name = "Основы функционального анализа",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 55,
                name = "Производственная практика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 6
    Semester(
        key = "semester_6",
        label = "Весна 2028",
        subjects = listOf(
            Subject(
                id = 56,
                name = "Программирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 57,
                name = "Производственная практика (вожатская)",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 58,
                name = "Численные методы",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 59,
                name = "Теория и методика обучения информатике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 60,
                name = "Теория и методика обучения математике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 61,
                name = "Геометрия",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 62,
                name = "Обучение лиц с ОВЗ и особыми образовательными потребностями",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 63,
                name = "Учебная практика \"Психолого-педагогическое сопровождение обучающихся с ОВЗ\"",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 64,
                name = "Основы вожатской деятельности",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 65,
                name = "Научно-исследовательская работа",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 66,
                name = "Безопасность жизнедеятельности",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 7
    Semester(
        key = "semester_7",
        label = "Осень 2029",
        subjects = listOf(
            Subject(
                id = 67,
                name = "Компьютерное моделирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 68,
                name = "Теория и методика обучения информатике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 69,
                name = "Теория и методика обучения математике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 70,
                name = "Технология и организация воспитательных практик",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 71,
                name = "Комплексный анализ",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 72,
                name = "История информатики",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 73,
                name = "История математики",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 74,
                name = "Основы образовательной робототехники",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 75,
                name = "Программирование на Python",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 76,
                name = "Производственная практика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 77,
                name = "Философия",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 78,
                name = "Экономика образования",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 8
    Semester(
        key = "semester_8",
        label = "Весна 2029",
        subjects = listOf(
            Subject(
                id = 79,
                name = "Производственная педагогическая практика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 80,
                name = "Компьютерное моделирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 81,
                name = "Теория и методика обучения информатике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 82,
                name = "Теория и методика обучения математике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 83,
                name = "Научно-исследовательская работа",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 84,
                name = "Компьютерные сети и сетевые технологии",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 85,
                name = "Компьютерная графика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 86,
                name = "Объектно-ориентированный анализ и программирование",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 87,
                name = "Практикум решения задач по информатике",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 88,
                name = "Практикум решения задач по математике",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 89,
                name = "Современные технологии оценивания результатов обучения",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 9
    Semester(
        key = "semester_9",
        label = "Осень 2030",
        subjects = listOf(
            Subject(
                id = 90,
                name = "Производственная педагогическая практика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 91,
                name = "Основы искусственного интеллекта",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 92,
                name = "Теория и методика обучения информатике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 93,
                name = "Теория и методика обучения математике",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 94,
                name = "Основы визуального программирования (Lazarus)",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 95,
                name = "Основы логического программирования",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 96,
                name = "Проектирование и разработка образовательных мультимедийных ресурсов",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 97,
                name = "Производственная практика",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 98,
                name = "Стереометрия в школе",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 99,
                name = "Экономическая культура и антикоррупционное поведение",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    ),

    // Семестр 10
    Semester(
        key = "semester_10",
        label = "Весна 2030",
        subjects = listOf(
            Subject(
                id = 100,
                name = "Выполнение и защита выпускной квалификационной работы",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 101,
                name = "Подготовка к сдаче и сдача государственного экзамена",
                examType = "Экзамен",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 102,
                name = "Информационная безопасность и защита информации",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 103,
                name = "Научно-исследовательская работа",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 104,
                name = "Web-технологии",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 105,
                name = "Дополнительные главы методики обучения информатике",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 106,
                name = "Дополнительные главы методики обучения математике",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 107,
                name = "Конкурсные задачи по информатике",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 108,
                name = "Конкурсные задачи по математике",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 109,
                name = "Проектирование информационных систем (дисциплина по выбору)",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 110,
                name = "Экстремальные задачи в школьном курсе математики (дисциплина по выбору)",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            ),
            Subject(
                id = 111,
                name = "Технологии дистанционного обучения",
                examType = "Зачёт",
                grade = "",
                teacher = "",
                details = emptyList()
            )
        )
    )
)