package com.example.opios.domain.model

data class DetailItem(
    val name: String,
    val type: String,
    val score: String,
    val date: String
)

data class Subject(
    val id: Int,
    val name: String,
    val examType: String,
    val grade: String,
    val teacher: String = "",
    val details: List<DetailItem>
)

data class Semester(
    val key: String,
    val label: String,
    val subjects: List<Subject>
)