package com.example.calculator_project.data.repository

import com.example.calculator_project.data.local.dao.SavedTripDao
import com.example.calculator_project.data.mapper.toDomain
import com.example.calculator_project.data.mapper.toEntity
import com.example.calculator_project.domain.model.SavedTrip
import com.example.calculator_project.domain.repository.SavedTripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavedTripRepositoryImpl(
    private val dao: SavedTripDao
) : SavedTripRepository {
    override fun getAllTrips(): Flow<List<SavedTrip>> {
        return dao.getAllSavedTrips().map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun saveTrip(trip: SavedTrip) {
        dao.insertTrip(trip.toEntity())
    }

    override suspend fun deleteTrip(trip: SavedTrip) {
        dao.deleteTrip(trip.toEntity())
    }

    override suspend fun getTripById(id: Long): SavedTrip? {
        return dao.getTripById(id)?.toDomain()
    }
}