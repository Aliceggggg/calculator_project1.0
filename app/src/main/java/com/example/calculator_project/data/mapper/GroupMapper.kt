package com.example.calculator_project.data.mapper

import com.example.calculator_project.data.local.entity.GroupEntity
import com.example.calculator_project.domain.model.Group

fun GroupEntity.toDomain(): Group {
    return Group(
        id = this.id,
        name = this.name
    )
}

fun Group.toEntity(): GroupEntity {
    return GroupEntity(
        id = this.id,
        name = this.name
    )
}