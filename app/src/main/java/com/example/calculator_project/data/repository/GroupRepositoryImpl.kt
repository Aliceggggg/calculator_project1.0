package com.example.calculator_project.data.repository

import com.example.calculator_project.data.local.dao.GroupDao
import com.example.calculator_project.data.mapper.toDomain
import com.example.calculator_project.data.mapper.toEntity
import com.example.calculator_project.domain.model.Group
import com.example.calculator_project.domain.repository.GroupRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GroupRepositoryImpl(
    private val dao: GroupDao
) : GroupRepository {

    override fun getAllGroups(): Flow<List<Group>> {
        return dao.getAllGroups().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun addGroup(group: Group) {
        dao.insertGroup(group.toEntity())
    }

    override suspend fun deleteGroup(group: Group) {
        dao.deleteGroup(group.toEntity())
    }
}