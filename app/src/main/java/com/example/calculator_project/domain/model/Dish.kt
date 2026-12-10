package com.example.calculator_project.domain.model

data class Dish(
    val id: Long = 0,
    val name: String,
    val description: String,
    val ingredients: List<Ingredient>,
    val mealTypes: List<MealType> = emptyList()
)