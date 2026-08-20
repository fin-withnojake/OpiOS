package com.example.opios.data.local.entity

import androidx.room.*

@Entity(tableName = "works")
data class WorkEntity(
    @PrimaryKey
    val id: String,            // UUID
    val title: String,
    val subject: String,
    val dueDate: String? = null, // формат "dd-MM-yyyy"
    val isCompleted: Boolean = false,
    val fileUrl: String? = null,
    val description: String? = null,
    val isArchived: Boolean = false
)