package com.example.opios.presentation.reference

import java.util.UUID

data class WorkItem(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var subject: String,
    var dueDate: String? = null,
    var status: Boolean = false,
    var fileUrl: String? = null,
    var description: String? = null,
    var isArchived: Boolean = false
)