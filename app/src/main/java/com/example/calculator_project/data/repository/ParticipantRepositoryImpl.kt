package com.example.calculator_project.data.repository

import com.example.calculator_project.data.local.dao.ParticipantDao
import com.example.calculator_project.data.mapper.toDomain
import com.example.calculator_project.data.mapper.toEntity
import com.example.calculator_project.domain.model.Participant
import com.example.calculator_project.domain.repository.ParticipantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ParticipantRepositoryImpl(
    private val dao: ParticipantDao
) : ParticipantRepository {

    override fun getParticipantsByGroupId(
        groupId: Long
    ): Flow<List<Participant>> {

        return dao
            .getParticipantsByGroupId(groupId)
            .map { entities ->

                entities.map {
                    it.toDomain()
                }

            }

    }

    override suspend fun addParticipant(
        participant: Participant
    ) {

        dao.insertParticipant(
            participant.toEntity()
        )

    }

    override suspend fun deleteParticipant(
        participant: Participant
    ) {

        dao.deleteParticipant(
            participant.toEntity()
        )

    }

    override suspend fun updateParticipant(participant: Participant) {
        dao.updateParticipant(participant.toEntity())
    }
}