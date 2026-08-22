package com.example.opios.data.mapper

import com.example.opios.data.local.entity.WorkEntity
import com.example.opios.presentation.reference.WorkItem

fun WorkItem.toEntity(): WorkEntity {
    return WorkEntity(
        id = id,
        title = title,
        subject = subject,
        dueDate = dueDate, // уже в формате dd.MM.yyyy
        isCompleted = status,
        fileUrl = fileUrl,
        description = description,
        isArchived = isArchived
    )
}

fun WorkEntity.toDomain(): WorkItem {
    return WorkItem(
        id = id,
        title = title,
        subject = subject,
        dueDate = dueDate,
        status = isCompleted,
        fileUrl = fileUrl,
        description = description,
        isArchived = isArchived
    )
}