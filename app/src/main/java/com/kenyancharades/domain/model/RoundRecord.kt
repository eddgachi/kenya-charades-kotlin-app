package com.kenyancharades.domain.model

import java.util.UUID

data class RoundRecord(
    val roundId: String = UUID.randomUUID().toString(),
    val matchId: String,
    val teamName: String,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
    val nearHits: Int,
    val longestStreak: Int,
    val pointsEarned: Int,
    val stealEarned: Boolean,
    val roundDurationSeconds: Int,
    val wordsAttempted: List<WordAttempt>   // nested JSON
)

data class WordAttempt(
    val word: String,
    val outcome: WordOutcome
)