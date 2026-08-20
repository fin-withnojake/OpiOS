package com.example.opios.data.local.entity

import androidx.room.*
@Entity(tableName = "groups")
data class GroupEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,         // "31101"
    val course: Int? = null,
    val faculty: String? = null
)