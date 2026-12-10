package com.example.calculator_project.presentation.screens.dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator_project.domain.repository.DishRepository

class AddDishViewModelFactory(
    private val repository: DishRepository,
    private val dishId: Long? = null // <-- Добавили сюда dishId
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Передаем dishId в ViewModel
        return AddDishViewModel(repository, dishId) as T
    }
}