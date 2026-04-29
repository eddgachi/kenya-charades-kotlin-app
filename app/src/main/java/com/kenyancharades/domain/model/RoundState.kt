package com.kenyancharades.domain.model

sealed class RoundState {
    object Idle : RoundState()
    object PreRound : RoundState()   // "No Speaking" banner
    data class Active(
        val currentWord: Word,
        val timeLeft: Int,
        val correctCount: Int,
        val wrongCount: Int,
        val skippedCount: Int,
        val nearHitCount: Int,
        val currentStreak: Int,
        val longestStreak: Int,
        val pointsThisRound: Int
    ) : RoundState()

    data class StealOpportunity(
        val stealingTeam: Team,
        val lastWord: Word,
        val timeLeft: Int
    ) : RoundState()

    data class Ended(val summary: RoundSummary) : RoundState()
}

data class RoundSummary(
    val teamName: String,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val nearHits: Int,
    val longestStreak: Int,
    val pointsEarned: Int,
    val wordsAttempted: List<WordAttempt>
)