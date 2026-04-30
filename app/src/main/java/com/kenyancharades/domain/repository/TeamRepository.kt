package com.kenyancharades.domain.repository

import com.kenyancharades.domain.model.Team

interface TeamRepository {
    fun createTeams(names: List<String>): List<Team>
    fun updateTeamScore(teamId: String, newScore: Int)
    fun getCurrentTeams(): List<Team>
    fun resetTeams()
}
