package com.example.calculator_project.data.repository

import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.domain.repository.DishRepository
import com.example.calculator_project.data.local.dao.DishDao
import com.example.calculator_project.data.mapper.toDomain
import com.example.calculator_project.data.mapper.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DishRepositoryImpl(
    private val dao: DishDao
) : DishRepository {

    override fun getAllDishes(): Flow<List<Dish>> {
        return dao.getAllDishes().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addDish(dish: Dish) {
        dao.insertDish(dish.toEntity())
    }

    override suspend fun deleteDish(dish: Dish) {
        dao.deleteDish(dish.toEntity())
    }

    override suspend fun getDishCount(): Int {
        return dao.getDishCount()
    }

    override suspend fun getDishById(id: Long): Dish? {
        return dao.getDishById(id)?.toDomain()
    }

    override suspend fun updateDish(dish: Dish) {
        dao.updateDish(dish.toEntity())
    }
}