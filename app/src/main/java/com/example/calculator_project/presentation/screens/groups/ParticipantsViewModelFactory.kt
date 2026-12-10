package com.example.calculator_project.presentation.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator_project.domain.repository.ParticipantRepository

class ParticipantsViewModelFactory(
    private val repository: ParticipantRepository,
    private val groupId: Long
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return ParticipantsViewModel(
            repository,
            groupId
        ) as T

    }
}