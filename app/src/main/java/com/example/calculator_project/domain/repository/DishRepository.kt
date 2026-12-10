package com.example.calculator_project.domain.repository

import com.example.calculator_project.domain.model.Dish
import kotlinx.coroutines.flow.Flow

interface DishRepository {

    fun getAllDishes(): Flow<List<Dish>>

    suspend fun getDishById(id: Long): Dish?

    suspend fun addDish(dish: Dish)

    suspend fun updateDish(dish: Dish)

    suspend fun deleteDish(dish: Dish)

    suspend fun getDishCount(): Int
}