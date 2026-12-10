package com.example.calculator_project.presentation.screens.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.SavedTrip
import com.example.calculator_project.domain.repository.SavedTripRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TripsViewModel(
    private val repository: SavedTripRepository
) : ViewModel() {

    val savedTrips: StateFlow<List<SavedTrip>> = repository.getAllTrips()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun deleteTrip(trip: SavedTrip) {
        viewModelScope.launch {
            repository.deleteTrip(trip)
        }
    }
}