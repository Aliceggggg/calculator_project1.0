package com.example.calculator_project.data.local.dao

import androidx.room.*
import com.example.calculator_project.data.local.entity.DishEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DishDao {

    @Query("SELECT * FROM dishes")
    fun getAllDishes(): Flow<List<DishEntity>>

    @Insert
    suspend fun insertDish(
        dish: DishEntity
    )

    @Query("SELECT * FROM dishes WHERE id = :id")
    suspend fun getDishById(id: Long): DishEntity?

    @Update
    suspend fun updateDish(
        dish: DishEntity
    )

    @Delete
    suspend fun deleteDish(
        dish: DishEntity
    )

    @Query("SELECT COUNT(*) FROM dishes")
    suspend fun getDishCount(): Int
}