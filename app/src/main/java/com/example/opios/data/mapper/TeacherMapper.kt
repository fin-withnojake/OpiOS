package com.example.opios.data.mapper

import com.example.opios.data.local.entity.TeacherEntity
import com.example.opios.presentation.services.Teacher

fun TeacherEntity.toDomain(): Teacher {
    return Teacher(
        id = id,
        name = fullName,
        position = position ?: "",
        email = email ?: "",
        phone = phone ?: ""
    )
}

fun Teacher.toEntity(): TeacherEntity {
    return TeacherEntity(
        id = id,
        fullName = name,
        position = position,
        email = email,
        phone = phone,
        department = null // в доменной модели Teacher нет department, но можно добавить, если нужно
    )
}