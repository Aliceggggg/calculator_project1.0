package com.example.calculator_project.domain.model

data class Participant(

    val id: Long = 0,
    val name: String,
    val type: ParticipantType,
    val maxCarryWeight: Double,
    val groupId: Long

)