package com.example.opios.data.mapper

import com.example.opios.data.local.entity.CourseEntity
import com.example.opios.presentation.reference.items.CourseItem

fun CourseItem.toEntity(): CourseEntity {
    return CourseEntity(
        id = id,
        title = title,
        subject = subject,
        url = url,
        progress = progress,
        isFromMoodle = isFromMoodle,
        moodleId = moodleId
    )
}

fun CourseEntity.toDomain(): CourseItem {
    return CourseItem(
        id = id,
        title = title,
        subject = subject,
        url = url,
        progress = progress,
        isFromMoodle = isFromMoodle,
        moodleId = moodleId
    )
}