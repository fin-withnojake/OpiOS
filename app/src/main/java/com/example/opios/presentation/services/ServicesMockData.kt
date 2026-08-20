package com.example.opios.presentation.services

data class Teacher(
    val id: Int,
    val name: String,
    val position: String,
    val email: String,
    val phone: String
)

data class Groupmate(
    val id: Int,
    val name: String,
    val birthday: String,
    val email: String,
    val phone: String
)

object ServicesMockData {
    val teachers = listOf(
        Teacher(1, "Абрамова Ирина Евгеньевна", "заведующий кафедрой", "abramovai@petrsu.ru", "(814-2) 57-55-53"),
        Teacher(2, "Абрамова Оксана Геннадьевна", "доцент", "oksana@petrsu.ru", "(814-2) 57-55-54"),
        Teacher(3, "Абуазаб Белаль Сулейман Абдалла", "старший преподаватель", "belal@petrsu.ru", "(814-2) 57-55-55"),
        Teacher(4, "Агапитова Екатерина Константиновна", "доцент", "agapitova@petrsu.ru", "(814-2) 57-55-56"),
        Teacher(5, "Адаев Багандыали Магомедалиевич", "профессор", "adaev@petrsu.ru", "(814-2) 57-55-57"),
        Teacher(6, "Азимов Эльдар Мехтиярович", "доцент", "azimov@petrsu.ru", "(814-2) 57-55-58"),
        Teacher(7, "Акулов Владимир Борисович", "профессор", "akulov@petrsu.ru", "(814-2) 57-55-59"),
        Teacher(8, "Акулова Ольга Витальевна", "доцент", "akulova@petrsu.ru", "(814-2) 57-55-60"),
        Teacher(9, "Александрова Анастасия Александровна", "старший преподаватель", "aleksandrova@petrsu.ru", "(814-2) 57-55-61"),
        Teacher(10, "Александрова Кристина Раймондовна", "доцент", "kristina@petrsu.ru", "(814-2) 57-55-62"),
        Teacher(11, "Алексеев Дмитрий Сергеевич", "профессор", "alekseev@petrsu.ru", "(814-2) 57-55-63"),
        Teacher(12, "Андреева Мария Владимировна", "доцент", "andreeva@petrsu.ru", "(814-2) 57-55-64"),
        Teacher(13, "Антонов Павел Николаевич", "старший преподаватель", "antonov@petrsu.ru", "(814-2) 57-55-65"),
        Teacher(14, "Архипова Елена Викторовна", "доцент", "arkhipova@petrsu.ru", "(814-2) 57-55-66"),
        Teacher(15, "Баранова Ольга Ивановна", "профессор", "baranova@petrsu.ru", "(814-2) 57-55-67"),
        Teacher(16, "Белов Сергей Александрович", "доцент", "belov@petrsu.ru", "(814-2) 57-55-68"),
        Teacher(17, "Беляева Татьяна Петровна", "старший преподаватель", "belyaeva@petrsu.ru", "(814-2) 57-55-69"),
        Teacher(18, "Богданов Игорь Васильевич", "профессор", "bogdanov@petrsu.ru", "(814-2) 57-55-70"),
        Teacher(19, "Большакова Наталья Алексеевна", "доцент", "bolshakova@petrsu.ru", "(814-2) 57-55-71"),
        Teacher(20, "Борисов Алексей Михайлович", "старший преподаватель", "borisov@petrsu.ru", "(814-2) 57-55-72")
    )

    val groupmates = listOf(
        Groupmate(1, "Иванов Иван Иванович", "15.03.2000", "ivanov@example.com", "+7-911-123-45-67"),
        Groupmate(2, "Петрова Анна Сергеевна", "22.07.2001", "petrova@example.com", "+7-911-234-56-78"),
        Groupmate(3, "Сидоров Максим Дмитриевич", "10.11.2000", "sidorov@example.com", "+7-911-345-67-89"),
        Groupmate(4, "Кузнецова Екатерина Алексеевна", "05.09.2001", "kuznetsova@example.com", "+7-911-456-78-90"),
        Groupmate(5, "Смирнов Алексей Викторович", "30.12.2000", "smirnov@example.com", "+7-911-567-89-01"),
        Groupmate(6, "Михайлова Дарья Павловна", "17.05.2001", "mikhailova@example.com", "+7-911-678-90-12"),
        Groupmate(7, "Федоров Артем Сергеевич", "08.08.2000", "fedorov@example.com", "+7-911-789-01-23"),
        Groupmate(8, "Соколова Виктория Андреевна", "23.11.2001", "sokolova@example.com", "+7-911-890-12-34"),
        Groupmate(9, "Тихонов Николай Дмитриевич", "14.02.2000", "tihonov@example.com", "+7-911-901-23-45"),
        Groupmate(10, "Орлова Екатерина Владимировна", "26.06.2001", "orlova@example.com", "+7-911-012-34-56")
    )
}