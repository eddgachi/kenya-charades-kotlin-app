package com.kenyancharades.domain.model

import java.util.UUID

data class Match(
    val matchId: String = UUID.randomUUID().toString(),
    val startTime: Long = System.currentTimeMillis(),
    val endTime: Long = 0,
    val winningTeam: String = "",
    val gameMode: String,     // "TARGET", "ROUNDS", "TIMED"
    val difficulty: Difficulty,
    val teams: List<String> = emptyList()  // team names for display
)