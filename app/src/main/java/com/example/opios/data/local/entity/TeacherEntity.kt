package com.example.opios.data.local.entity

import androidx.room.*

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val position: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val department: String? = null
)