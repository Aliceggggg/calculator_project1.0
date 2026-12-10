package com.example.calculator_project.data.mapper

import com.example.calculator_project.data.local.entity.ParticipantEntity
import com.example.calculator_project.domain.model.Participant
import com.example.calculator_project.domain.model.ParticipantType

fun ParticipantEntity.toDomain(): Participant {

    return Participant(
        id = id,
        name = name,
        type = ParticipantType.valueOf(type),
        maxCarryWeight = maxCarryWeight,
        groupId = groupId
    )

}

fun Participant.toEntity(): ParticipantEntity {

    return ParticipantEntity(
        id = id,
        name = name,
        type = type.name,
        maxCarryWeight = maxCarryWeight,
        groupId = groupId
    )

}
