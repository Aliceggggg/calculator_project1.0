package com.example.calculator_project.data.mapper

import com.example.calculator_project.data.local.entity.DishEntity
import com.example.calculator_project.domain.model.Dish
import com.example.calculator_project.domain.model.Ingredient
import com.example.calculator_project.domain.model.MealType
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()

fun DishEntity.toDomain(): Dish {
    val ingredientType = object : TypeToken<List<Ingredient>>() {}.type
    val mealTypeType = object : TypeToken<List<MealType>>() {}.type

    // Безопасное чтение (если поле null или битое - вернет пустой список)
    val parsedIngredients: List<Ingredient> = try {
        gson.fromJson(this.ingredients, ingredientType) ?: emptyList()
    } catch (e: Exception) { emptyList() }

    val parsedMealTypes: List<MealType> = try {
        gson.fromJson(this.mealTypes, mealTypeType) ?: emptyList()
    } catch (e: Exception) { emptyList() }

    return Dish(
        id = this.id,
        name = this.name,
        description = this.description,
        ingredients = parsedIngredients,
        mealTypes = parsedMealTypes
    )
}

fun Dish.toEntity(): DishEntity {
    return DishEntity(
        id = this.id,
        name = this.name,
        description = this.description,
        ingredients = gson.toJson(this.ingredients),
        // Если вдруг mealTypes равен null, Gson запишет строку "null",
        // поэтому на всякий случай подставляем пустой список
        mealTypes = gson.toJson(this.mealTypes ?: emptyList<MealType>())
    )
}