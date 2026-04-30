package com.kenyancharades.domain.model

interface RoundCompletionListener {
    fun onRoundCompleted(summary: RoundSummary, team: Team, duration: Int, stealEarned: Boolean)
}
