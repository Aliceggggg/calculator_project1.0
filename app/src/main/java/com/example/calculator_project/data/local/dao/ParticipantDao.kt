package com.example.calculator_project.data.local.dao

import androidx.room.*
import com.example.calculator_project.data.local.entity.ParticipantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ParticipantDao {

    @Query(
        "SELECT * FROM participants WHERE groupId = :groupId"
    )
    fun getParticipantsByGroupId(
        groupId: Long
    ): Flow<List<ParticipantEntity>>

    @Insert
    suspend fun insertParticipant(
        participant: ParticipantEntity
    )

    @Update
    suspend fun updateParticipant(participant: ParticipantEntity)

    @Delete
    suspend fun deleteParticipant(
        participant: ParticipantEntity
    )

}