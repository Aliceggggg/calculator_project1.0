package com.example.calculator_project.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_trips")
data class SavedTripEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupName: String,
    val daysCount: Int,
    val totalWeightKg: Double,
    val date: Long, // Время сохранения (timestamp)
    val mealPlanJson: String, // Сюда сохраним карту приемов пищи
    val productsJson: String, // Сюда сохраним список продуктов
    val participantLoadsJson: String // Сюда сохраним распределение веса
)