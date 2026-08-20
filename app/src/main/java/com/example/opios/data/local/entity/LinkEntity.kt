package com.example.opios.data.local.entity

import androidx.room.*

@Entity(tableName = "links")
data class LinkEntity(
    @PrimaryKey
    val id: String,            // UUID
    val name: String,
    val url: String,
    val subject: String,
    val tag: String,
    val isDefault: Boolean = false // системная ссылка
)