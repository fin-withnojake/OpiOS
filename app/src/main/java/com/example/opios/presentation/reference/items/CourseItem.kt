package com.example.opios.presentation.reference.items

data class CourseItem(
    val id: String,
    val title: String,
    val subject: String,
    val url: String,
    val progress: Int = 0,
    val isFromMoodle: Boolean = false,
    val moodleId: String? = null
)