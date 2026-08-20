package com.example.opios.data.mapper

import com.example.opios.data.local.entity.SemesterEntity
import com.example.opios.domain.model.Semester

fun SemesterEntity.toDomain(): Semester {
    // В доменной модели Semester есть список Subject, но его мы заполним отдельно
    return Semester(
        key = key,
        label = label,
        subjects = emptyList() // будет заполнено позже в репозитории
    )
}

fun Semester.toEntity(): SemesterEntity {
    return SemesterEntity(
        key = key,
        label = label
    )
}