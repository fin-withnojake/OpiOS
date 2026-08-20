package com.example.opios.data.local.entity

import androidx.room.*

@Entity(
    tableName = "detail_items",
    indices = [Index(value = ["subjectId"])]
)
data class DetailItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val subjectId: Int,
    val workName: String,
    val workType: String,
    val score: String,         // может быть "15" или "Зачтено"
    val maxScore: Int? = null,
    val date: String? = null   // "dd-MM-yyyy"
)