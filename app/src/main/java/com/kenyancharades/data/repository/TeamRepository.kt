package com.kenyancharades.data.repository

import com.kenyancharades.domain.model.Team
import java.util.UUID
import javax.inject.Inject

interface TeamRepository {
    fun createTeams(names: List<String>): List<Team>
    fun updateTeamScore(teamId: String, newScore: Int)
    fun getCurrentTeams(): List<Team>
    fun resetTeams()
}


class TeamRepositoryImpl @Inject constructor() : TeamRepository {
    private var teams = mutableListOf<Team>()

    override fun createTeams(names: List<String>): List<Team> {
        val defaultColors = listOf(0xFFBF0000, 0xFF006B3C, 0xFFF5A623, 0xFF4A90D9)
        teams = names.mapIndexed { index, name ->
            Team(
                id = UUID.randomUUID().toString(),
                name = name,
                color = defaultColors[index % defaultColors.size],
                score = 0
            )
        }.toMutableList()
        return teams
    }

    override fun updateTeamScore(teamId: String, newScore: Int) {
        val index = teams.indexOfFirst { it.id == teamId }
        if (index != -1) {
            teams[index] = teams[index].copy(score = newScore.coerceAtLeast(0))
        }
    }

    override fun getCurrentTeams(): List<Team> = teams

    override fun resetTeams() {
        teams.clear()
    }
}