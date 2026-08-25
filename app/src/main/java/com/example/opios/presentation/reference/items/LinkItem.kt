package com.example.opios.presentation.reference

import java.util.UUID

data class LinkItem(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var url: String,
    var subject: String,
    var tag: String,
    var isDefault: Boolean = false
)