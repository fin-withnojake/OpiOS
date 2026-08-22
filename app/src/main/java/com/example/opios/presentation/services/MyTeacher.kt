package com.example.opios.presentation.services

data class MyTeacher(
    val id: Int,
    val name: String,
    val position: String = "",
    val email: String = "",
    val phone: String = "",
    val subjects: List<String> = emptyList()
) {
    fun toTeacher(): Teacher = Teacher(
        id = id,
        name = name,
        position = position,
        email = email,
        phone = phone
    )
}