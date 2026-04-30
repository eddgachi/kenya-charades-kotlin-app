package com.kenyancharades.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kenyancharades.data.local.entity.MatchEntity
import com.kenyancharades.data.local.entity.RoundEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Insert
    suspend fun insertMatch(match: MatchEntity)

    @Insert
    suspend fun insertRound(round: RoundEntity)

    @Query("SELECT * FROM matches ORDER BY startTime DESC")
    fun getAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM round_records WHERE matchId = :matchId")
    suspend fun getRoundsForMatch(matchId: String): List<RoundEntity>

    @Query("UPDATE matches SET endTime = :endTime, winningTeam = :winningTeam WHERE matchId = :matchId")
    suspend fun updateMatchEnd(matchId: String, endTime: Long, winningTeam: String)

    @Query("UPDATE matches SET teamsJson = :teamsJson WHERE matchId = :matchId")
    suspend fun updateMatchTeams(matchId: String, teamsJson: String)
}