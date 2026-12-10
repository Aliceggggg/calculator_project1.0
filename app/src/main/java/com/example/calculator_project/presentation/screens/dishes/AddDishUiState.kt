package com.example.calculator_project.presentation.screens.dishes

import com.example.calculator_project.domain.model.Ingredient

data class AddDishUiState(
    val dishName: String = "",
    val dishDescription: String = "",
    val ingredients: List<Ingredient> = emptyList(),
    val ingredientName: String = "",
    val ingredientWeight: String = "",
    val ingredientError: String? = null,
    val dishNameError: String? = null,
    val editingIngredientId: Long? = null, // Если не null, мы редактируем ингредиент
    val allExistingIngredients: Set<String> = emptySet(), // Все продукты из всех блюд (для проверки)
    val suggestedReplacement: String? = null // Предложенный вариант при опечатке
)