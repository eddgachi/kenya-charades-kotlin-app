package com.kenyancharades.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kenyancharades.data.repository.MatchRepository
import com.kenyancharades.data.repository.TeamRepository
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.RoundCompletionListener
import com.kenyancharades.domain.model.RoundRecord
import com.kenyancharades.domain.model.RoundSummary
import com.kenyancharades.domain.model.Team
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val teamRepository: TeamRepository,
    private val matchRepository: MatchRepository
) : ViewModel(), RoundCompletionListener {

    private var currentMatchId: String? = null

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

    private val _navigationEvent = MutableSharedFlow<String>()
    val navigationEvent: SharedFlow<String> = _navigationEvent.asSharedFlow()

    fun resetMatch() {
        teamRepository.resetTeams()
        _teams.value = emptyList()
        _currentTeamIndex.value = 0
    }

    override fun onRoundCompleted(summary: RoundSummary, team: Team, duration: Int, stealEarned: Boolean) {
        saveRoundResult(summary, team, duration, stealEarned)
        adjustScore(team.id, summary.pointsEarned)
        if (checkWinner()) {
            endCurrentMatch(team)
            viewModelScope.launch { _navigationEvent.emit("winner_screen") }
        } else {
            nextTeam()
        }
    }

    private fun checkWinner(): Boolean {
        val targetScore = 25
        return teams.value.any { it.score >= targetScore }
    }

    fun startNewMatch(difficulty: Difficulty, gameMode: String = "TARGET") {
        viewModelScope.launch {
            currentMatchId = matchRepository.startMatch(difficulty, gameMode)
        }
    }

    fun endCurrentMatch(winningTeam: Team) {
        viewModelScope.launch {
            currentMatchId?.let { matchId ->
                matchRepository.endMatch(matchId, winningTeam.name, teams.value)
            }
        }
    }

    fun saveRoundResult(roundSummary: RoundSummary, team: Team, roundDuration: Int, stealEarned: Boolean) {
        viewModelScope.launch {
            currentMatchId?.let { matchId ->
                val roundRecord = RoundRecord(
                    roundId = UUID.randomUUID().toString(),
                    matchId = matchId,
                    teamName = team.name,
                    correct = roundSummary.correct,
                    wrong = roundSummary.wrong,
                    skipped = roundSummary.skipped,
                    nearHits = roundSummary.nearHits,
                    longestStreak = roundSummary.longestStreak,
                    pointsEarned = roundSummary.pointsEarned,
                    stealEarned = stealEarned,
                    roundDurationSeconds = roundDuration,
                    wordsAttempted = roundSummary.wordsAttempted
                )
                matchRepository.saveRound(roundRecord)
            }
        }
    }
}