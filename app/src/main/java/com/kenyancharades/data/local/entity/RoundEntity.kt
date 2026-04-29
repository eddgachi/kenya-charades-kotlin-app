package com.kenyancharades.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "round_records")
data class RoundEntity(
    @PrimaryKey val roundId: String,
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
    val wordsAttemptedJson: String   // store as JSON string
)