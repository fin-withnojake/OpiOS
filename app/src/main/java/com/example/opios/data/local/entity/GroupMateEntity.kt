package com.example.opios.data.local.entity

import androidx.room.*

@Entity(
    tableName = "group_mates",
    indices = [Index(value = ["groupId"])]
)
data class GroupMateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val groupId: Int,
    val fullName: String,
    val birthday: String? = null, // "dd-MM-yyyy"
    val email: String? = null,
    val phone: String? = null
)