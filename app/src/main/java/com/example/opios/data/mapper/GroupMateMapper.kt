package com.example.opios.data.mapper

import com.example.opios.data.local.entity.GroupMateEntity
import com.example.opios.presentation.services.Groupmate

fun GroupMateEntity.toDomain(): Groupmate {
    return Groupmate(
        id = id,
        name = fullName,
        birthday = birthday ?: "",
        email = email ?: "",
        phone = phone ?: ""
    )
}

fun Groupmate.toEntity(groupId: Int): GroupMateEntity {
    return GroupMateEntity(
        id = id,
        groupId = groupId,
        fullName = name,
        birthday = birthday,
        email = email,
        phone = phone
    )
}