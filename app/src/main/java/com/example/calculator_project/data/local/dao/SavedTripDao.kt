package com.example.calculator_project.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.calculator_project.data.local.entity.SavedTripEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedTripDao {
    @Query("SELECT * FROM saved_trips ORDER BY date DESC")
    fun getAllSavedTrips(): Flow<List<SavedTripEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTrip(trip: SavedTripEntity)

    @Delete
    suspend fun deleteTrip(trip: SavedTripEntity)

    @Query("SELECT * FROM saved_trips WHERE id = :id")
    suspend fun getTripById(id: Long): SavedTripEntity?
}