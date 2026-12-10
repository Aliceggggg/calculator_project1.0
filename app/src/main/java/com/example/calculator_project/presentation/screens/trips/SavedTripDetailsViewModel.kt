package com.example.calculator_project.presentation.screens.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.SavedTrip
import com.example.calculator_project.domain.repository.SavedTripRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SavedTripDetailsViewModel(
    private val repository: SavedTripRepository,
    private val tripId: Long
) : ViewModel() {

    private val _trip = MutableStateFlow<SavedTrip?>(null)
    val trip: StateFlow<SavedTrip?> = _trip

    init {
        viewModelScope.launch {
            _trip.value = repository.getTripById(tripId)
        }
    }
}