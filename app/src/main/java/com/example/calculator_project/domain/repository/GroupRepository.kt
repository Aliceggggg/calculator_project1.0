package com.example.calculator_project.domain.repository

import com.example.calculator_project.domain.model.Group
import kotlinx.coroutines.flow.Flow

interface GroupRepository {
    fun getAllGroups(): Flow<List<Group>>
    suspend fun addGroup(group: Group)
    suspend fun deleteGroup(group: Group)
}