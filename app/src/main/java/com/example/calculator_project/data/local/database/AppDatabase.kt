package com.example.calculator_project.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.calculator_project.data.local.dao.*
import com.example.calculator_project.data.local.entity.*

@Database(
    entities = [
        DishEntity::class,
        GroupEntity::class,
        ParticipantEntity::class,
        SavedTripEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dishDao(): DishDao
    abstract fun groupDao(): GroupDao
    abstract fun participantDao(): ParticipantDao
    abstract fun savedTripDao(): SavedTripDao
}

