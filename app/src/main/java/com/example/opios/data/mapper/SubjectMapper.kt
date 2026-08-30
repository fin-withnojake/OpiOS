package com.example.opios.data.mapper

import com.example.opios.data.local.entity.SubjectEntity
import com.example.opios.domain.model.DetailItem
import com.example.opios.domain.model.Subject

fun SubjectEntity.toDomain(details: List<DetailItem> = emptyList()): Subject {
    return Subject(
        id = id,
        name = name,
        examType = examType ?: "",
        grade = grade ?: "",
        teacher = teacherName ?: "",
        details = details
    )
}

fun Subject.toEntity(semesterKey: String): SubjectEntity {
    return SubjectEntity(
        id = id,
        semesterKey = semesterKey,
        name = name,
        examType = examType.ifEmpty { null },   // пустую строку превращаем в null
        teacherName = teacher.ifEmpty { null }, // пустую строку превращаем в null
        grade = grade.ifEmpty { null }          // пустую строку превращаем в null
    )
}