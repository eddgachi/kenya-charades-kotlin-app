package com.kenyancharades.domain.model

enum class Difficulty { EASY, MEDIUM, HARD }
enum class WordOutcome { CORRECT, WRONG, SKIPPED, NEAR_HIT }

data class Word(
    val id: Int = 0,
    val text: String,
    val category: String,
    val pack: String,          // "KENYA_CORE", "CLASSIC", "CUSTOM"
    val difficulty: Difficulty,
    val wordCount: Int,
    val isCustom: Boolean = false,
    val timesPlayed: Int = 0,
    val timesCorrect: Int = 0
)