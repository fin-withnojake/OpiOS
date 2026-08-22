package com.example.opios.data.provider

import com.example.opios.presentation.reference.LinkItem

object SystemLinksProvider {
    val systemLinks = listOf(
        LinkItem(
            id = "system_1",
            name = "первашам!",
            url = "https://petrsu.ru/page/students/freshman",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            id = "system_2",
            name = "ЦПО ПетрГУ",
            url = "https://student.petrsu.ru/?ysclid=mt1on8t88170003309",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            id = "system_3",
            name = "Бот ЦПО ПетрГУ",
            url = "https://t.me/StudentPetrsuBot?ysclid=mt1onuxdk6178599686",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            id = "system_4",
            name = "ИАИС ПетрГУ",
            url = "https://petrsu.ru/page/science/informatization/portal-iias?ysclid=mt1ooddkz4983271198",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            id = "system_5",
            name = "Moodle ПетрГУ",
            url = "https://moodle2.petrsu.ru/",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            id = "system_6",
            name = "Образовательный портал ПетрГУ",
            url = "https://edu.petrsu.ru/?ysclid=mt1op2lapn341180735",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        ),
        LinkItem(
            id = "system_7",
            name = "Электронная библиотека ПетрГУ",
            url = "https://elibrary.petrsu.ru/?ysclid=mt1opngdyi224870171",
            subject = "ПетрГУ",
            tag = "Сервис",
            isDefault = true
        )
    )
}