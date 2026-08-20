package com.example.opios.data.local.entity

import androidx.room.*

@Entity(tableName = "courses")
data class CourseEntity(
    @PrimaryKey
    val id: String,            // UUID
    val title: String,
    val subject: String,
    val url: String,
    val progress: Int = 0      // 0..100
)