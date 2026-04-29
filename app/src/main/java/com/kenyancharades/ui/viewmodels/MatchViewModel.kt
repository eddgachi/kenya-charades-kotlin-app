package com.kenyancharades.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kenyancharades.domain.model.Team
import com.kenyancharades.domain.repository.TeamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val teamRepository: TeamRepository
) : ViewModel() {

    private val _teams = MutableStateFlow<List<Team>>(emptyList())
    val teams: StateFlow<List<Team>> = _teams.asStateFlow()

    private val _currentTeamIndex = MutableStateFlow(0)
    val currentTeamIndex: StateFlow<Int> = _currentTeamIndex.asStateFlow()

    val currentTeam: StateFlow<Team?> = combine(_teams, _currentTeamIndex) { teams, index ->
        teams.getOrNull(index)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun setupTeams(teamNames: List<String>) {
        val newTeams = teamRepository.createTeams(teamNames)
        _teams.value = newTeams
        _currentTeamIndex.value = 0
    }

    fun adjustScore(teamId: String, delta: Int) {
        val team = _teams.value.find { it.id == teamId } ?: return
        val newScore = team.score + delta
        teamRepository.updateTeamScore(teamId, newScore)
        _teams.value = teamRepository.getCurrentTeams()
    }

    fun nextTeam() {
        if (_teams.value.isEmpty()) return
        val nextIndex = (_currentTeamIndex.value + 1) % _teams.value.size
        _currentTeamIndex.value = nextIndex
    }

    fun resetMatch() {
        teamRepository.resetTeams()
        _teams.value = emptyList()
        _currentTeamIndex.value = 0
    }
}