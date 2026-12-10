package com.example.calculator_project.presentation.screens.dishes

import com.example.calculator_project.domain.model.Dish

data class DishUiState(
    val dishes: List<Dish> = emptyList(), // Это отфильтрованный список для показа
    val dishCount: Int = 0,
    val allIngredients: List<String> = emptyList(), // Все доступные продукты
    val excludedIngredients: Set<String> = emptySet(), // Те, которые исключили
    val searchQuery: String = ""
)