package com.example.calculator_project.domain.repository

import com.example.calculator_project.domain.model.Participant
import kotlinx.coroutines.flow.Flow

interface ParticipantRepository {

    fun getParticipantsByGroupId(
        groupId: Long
    ): Flow<List<Participant>>

    suspend fun addParticipant(
        participant: Participant
    )

    suspend fun deleteParticipant(
        participant: Participant
    )

    suspend fun updateParticipant(
        participant: Participant
    )

}