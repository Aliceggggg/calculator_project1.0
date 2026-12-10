package com.example.calculator_project.presentation.screens.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator_project.domain.repository.SavedTripRepository

class SavedTripDetailsViewModelFactory(
    private val repository: SavedTripRepository,
    private val tripId: Long
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SavedTripDetailsViewModel(repository, tripId) as T
    }
}