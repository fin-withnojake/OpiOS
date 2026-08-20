package com.example.opios.data.local.entity

import androidx.room.*

@Entity(
    tableName = "schedule_entries",
    indices = [Index(value = ["groupId", "date"])]
)
data class ScheduleEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val groupId: Int,
    val date: String,          // "dd-MM-yyyy"
    val timeStart: String,     // "HH:mm"
    val timeEnd: String,       // "HH:mm"
    val subject: String,
    val lessonType: String,
    val teacherId: Int? = null,
    val teacherName: String? = null,
    val room: String? = null,
    val onlineLink: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
)