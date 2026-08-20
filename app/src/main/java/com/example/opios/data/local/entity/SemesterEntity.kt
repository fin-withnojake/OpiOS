package com.example.opios.data.local.entity

import androidx.room.*

@Entity(tableName = "semesters")
data class SemesterEntity(
    @PrimaryKey
    val key: String,           // "spring2025"
    val label: String          // "Весна 2025"
)