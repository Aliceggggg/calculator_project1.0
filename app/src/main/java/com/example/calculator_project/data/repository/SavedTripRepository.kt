package com.example.calculator_project.domain.repository

import com.example.calculator_project.domain.model.SavedTrip
import kotlinx.coroutines.flow.Flow

interface SavedTripRepository {
    fun getAllTrips(): Flow<List<SavedTrip>>
    suspend fun saveTrip(trip: SavedTrip)
    suspend fun deleteTrip(trip: SavedTrip)

    suspend fun getTripById(id: Long): SavedTrip?
}