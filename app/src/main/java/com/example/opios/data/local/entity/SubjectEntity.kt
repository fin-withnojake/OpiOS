package com.example.opios.data.local.entity

import androidx.room.*

// SubjectEntity.kt
@Entity(tableName = "subjects", indices = [Index(value = ["semesterKey", "name"])])
data class SubjectEntity(
    @PrimaryKey // убрали autoGenerate = true
    val id: Int,
    val semesterKey: String,
    val name: String,
    val examType: String? = null,
    val teacherName: String? = null,
    val grade: String? = null
)