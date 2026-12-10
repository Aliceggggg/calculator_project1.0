package com.example.calculator_project.presentation.screens.groups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calculator_project.domain.model.Group
import com.example.calculator_project.domain.repository.GroupRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class GroupsUiState(
    val groups: List<Group> = emptyList()
)

class GroupsViewModel(
    private val repository: GroupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GroupsUiState())
    val uiState: StateFlow<GroupsUiState> = _uiState

    init {
        viewModelScope.launch {
            repository.getAllGroups().collect { groups ->
                _uiState.value = GroupsUiState(groups = groups)
            }
        }
    }

    fun addGroup(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addGroup(Group(name = name))
        }
    }

    fun deleteGroup(group: Group) {
        viewModelScope.launch {
            repository.deleteGroup(group)
        }
    }
}