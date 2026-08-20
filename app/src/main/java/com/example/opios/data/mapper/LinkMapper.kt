package com.example.opios.data.mapper

import com.example.opios.data.local.entity.LinkEntity
import com.example.opios.presentation.reference.LinkItem

fun LinkItem.toEntity(): LinkEntity {
    return LinkEntity(
        id = id,
        name = name,
        url = url,
        subject = subject,
        tag = tag,
        isDefault = isDefault
    )
}

fun LinkEntity.toDomain(): LinkItem {
    return LinkItem(
        id = id,
        name = name,
        url = url,
        subject = subject,
        tag = tag,
        isDefault = isDefault
    )
}