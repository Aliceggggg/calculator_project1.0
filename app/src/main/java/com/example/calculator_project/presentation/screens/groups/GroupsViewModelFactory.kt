package com.example.calculator_project.presentation.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.calculator_project.domain.repository.GroupRepository

class GroupsViewModelFactory(
    private val repository: GroupRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return GroupsViewModel(repository) as T
    }
}