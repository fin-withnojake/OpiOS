package com.example.opios.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,            // UUID
    val title: String,
    val subject: String,
    val url: String,
    val progress: Int = 0,      // 0..100
    val isFromMoodle: Boolean = false,
    val moodleId: String? = null
)