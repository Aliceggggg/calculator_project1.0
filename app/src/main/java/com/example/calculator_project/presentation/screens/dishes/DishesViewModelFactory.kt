package com.example.calculator_project.presentation.screens.dishes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator_project.domain.repository.DishRepository

class DishesViewModelFactory(
    private val repository: DishRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DishesViewModel::class.java)) {
            return DishesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}