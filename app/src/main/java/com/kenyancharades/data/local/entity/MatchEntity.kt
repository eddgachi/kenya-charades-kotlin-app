package com.kenyancharades.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val matchId: String,
    val startTime: Long,
    val endTime: Long,
    val winningTeam: String,
    val gameMode: String,
    val difficulty: String,
    val teamsJson: String = ""  // JSON array of team names
)