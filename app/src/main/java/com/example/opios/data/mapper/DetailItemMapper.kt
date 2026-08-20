package com.example.opios.data.mapper

import com.example.opios.data.local.entity.DetailItemEntity
import com.example.opios.domain.model.DetailItem

fun DetailItemEntity.toDomain(): DetailItem {
    return DetailItem(
        name = workName,
        type = workType,
        score = score,
        date = date ?: "",
        maxScore = maxScore ?: 0
    )
}

fun DetailItem.toEntity(subjectId: Int): DetailItemEntity {
    return DetailItemEntity(
        subjectId = subjectId,
        workName = name,
        workType = type,
        score = score,
        maxScore = maxScore,
        date = date
    )
}