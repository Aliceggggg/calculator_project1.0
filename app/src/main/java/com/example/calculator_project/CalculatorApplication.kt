package com.example.calculator_project

import android.app.Application
import com.example.calculator_project.data.local.database.DatabaseProvider
import com.example.calculator_project.data.repository.DishRepositoryImpl
import com.example.calculator_project.data.repository.GroupRepositoryImpl
import com.example.calculator_project.data.repository.ParticipantRepositoryImpl
import com.example.calculator_project.data.repository.SavedTripRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CalculatorApplication : Application() {
    val database by lazy { DatabaseProvider.getDatabase(this) }

    val dishRepository by lazy { DishRepositoryImpl(database.dishDao()) }
    val groupRepository by lazy { GroupRepositoryImpl(database.groupDao()) }

    val participantRepository by lazy { ParticipantRepositoryImpl(database.participantDao()) }

    val savedTripRepository by lazy { SavedTripRepositoryImpl(database.savedTripDao()) }

    suspend fun clearDatabase() {
        withContext(Dispatchers.IO) {
            database.clearAllTables()
        }
    }
}