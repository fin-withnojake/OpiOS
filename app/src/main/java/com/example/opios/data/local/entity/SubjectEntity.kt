package com.example.opios.data.local.entity

import androidx.room.*

@Entity(
    tableName = "subjects",
    indices = [Index(value = ["semesterKey", "name"])]
)
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val semesterKey: String,
    val name: String,
    val examType: String? = null, // "Экзамен" / "Зачёт"
    val teacherName: String? = null,
    val grade: String? = null     // итоговая оценка, если известна
)