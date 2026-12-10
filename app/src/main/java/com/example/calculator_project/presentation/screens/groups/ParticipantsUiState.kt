package com.example.calculator_project.presentation.screens.groups

import com.example.calculator_project.domain.model.Participant

data class ParticipantsUiState(

    val participants: List<Participant> = emptyList()

)