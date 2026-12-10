package com.example.calculator_project.domain.model

data class Trip(

    val id: Long = 0,

    val groupId: Long,

    val daysCount: Int,

    val loadLevel: LoadLevel

)