package com.example.calculator_project.presentation.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.Participant
import com.example.calculator_project.domain.model.ParticipantType
import com.example.calculator_project.domain.repository.ParticipantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ParticipantsViewModel(
    private val repository: ParticipantRepository,
    private val groupId: Long
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            ParticipantsUiState()
        )

    val uiState: StateFlow<ParticipantsUiState> =
        _uiState

    init {

        viewModelScope.launch {

            repository
                .getParticipantsByGroupId(groupId)
                .collect {

                    _uiState.value =
                        ParticipantsUiState(
                            participants = it
                        )

                }

        }

    }

    fun addTestParticipant() {

        viewModelScope.launch {

            repository.addParticipant(

                Participant(
                    name = "Алиса",
                    type = ParticipantType.WOMAN,
                    maxCarryWeight = 7.0,
                    groupId = groupId
                )

            )

        }

    }

    fun addParticipant(
        name: String,
        type: ParticipantType,
        maxCarryWeight: Double
    ) {

        if (name.isBlank()) return

        viewModelScope.launch {

            repository.addParticipant(

                Participant(
                    name = name,
                    type = type,
                    maxCarryWeight = maxCarryWeight,
                    groupId = groupId
                )

            )

        }

    }


    fun deleteParticipant(
        participant: Participant
    ) {

        viewModelScope.launch {

            repository.deleteParticipant(
                participant
            )

        }

    }

    fun updateParticipant(participant: Participant) {
        viewModelScope.launch {
            repository.updateParticipant(participant)
        }
    }

}