package com.example.calculator_project.presentation.screens.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator_project.domain.repository.DishRepository
import com.example.calculator_project.domain.repository.GroupRepository
import com.example.calculator_project.domain.repository.ParticipantRepository
import com.example.calculator_project.domain.repository.SavedTripRepository

class CalculatorViewModelFactory(
    private val groupRepository: GroupRepository,
    private val dishRepository: DishRepository,
    private val participantRepository: ParticipantRepository,
    private val savedTripRepository: SavedTripRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CalculatorViewModel::class.java)) {
            return CalculatorViewModel(
                groupRepository,
                dishRepository,
                participantRepository,
                savedTripRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}