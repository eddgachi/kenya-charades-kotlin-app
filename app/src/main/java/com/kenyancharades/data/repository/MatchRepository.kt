package com.kenyancharades.data.repository

import com.kenyancharades.data.local.dao.MatchDao
import com.kenyancharades.data.local.entity.MatchEntity
import com.kenyancharades.data.local.entity.RoundEntity
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.Match
import com.kenyancharades.domain.model.RoundRecord
import com.kenyancharades.domain.model.Team
import com.kenyancharades.domain.model.WordAttempt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject

interface MatchRepository {
    suspend fun startMatch(difficulty: Difficulty, gameMode: String): String  // returns matchId
    suspend fun endMatch(matchId: String, winningTeam: String, teams: List<Team>)
    suspend fun saveRound(round: RoundRecord)
    fun getAllMatches(): Flow<List<Match>>
    suspend fun getRoundsForMatch(matchId: String): List<RoundRecord>
}


class MatchRepositoryImpl @Inject constructor(
    private val matchDao: MatchDao
) : MatchRepository {

    override suspend fun startMatch(difficulty: Difficulty, gameMode: String): String {
        val matchId = UUID.randomUUID().toString()
        val match = MatchEntity(
            matchId = matchId,
            startTime = System.currentTimeMillis(),
            endTime = 0,
            winningTeam = "",
            gameMode = gameMode,
            difficulty = difficulty.name
        )
        matchDao.insertMatch(match)
        return matchId
    }

    override suspend fun endMatch(matchId: String, winningTeam: String, teams: List<Team>) {
        matchDao.updateMatchEnd(matchId, System.currentTimeMillis(), winningTeam)
        // Save team names as JSON for display
        val teamNamesJson = org.json.JSONArray(teams.map { it.name }).toString()
        matchDao.updateMatchTeams(matchId, teamNamesJson)
    }

    override suspend fun saveRound(round: RoundRecord) {
        val roundEntity = RoundEntity(
            roundId = round.roundId,
            matchId = round.matchId,
            teamName = round.teamName,
            correct = round.correct,
            wrong = round.wrong,
            skipped = round.skipped,
            nearHits = round.nearHits,
            longestStreak = round.longestStreak,
            pointsEarned = round.pointsEarned,
            stealEarned = round.stealEarned,
            roundDurationSeconds = round.roundDurationSeconds,
            wordsAttemptedJson = convertWordsAttemptedToJson(round.wordsAttempted)
        )
        matchDao.insertRound(roundEntity)
    }

    override fun getAllMatches(): Flow<List<Match>> {
        return matchDao.getAllMatches().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getRoundsForMatch(matchId: String): List<RoundRecord> {
        return matchDao.getRoundsForMatch(matchId).map { it.toDomain() }
    }

    private fun convertWordsAttemptedToJson(words: List<WordAttempt>): String {
        val jsonArray = JSONArray()
        words.forEach { wordAttempt ->
            val obj = JSONObject()
            obj.put("word", wordAttempt.word)
            obj.put("outcome", wordAttempt.outcome.name)
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }
}

fun parseWordsAttemptedJson(json: String): List<WordAttempt> {
    val list = mutableListOf<WordAttempt>()
    try {
        val jsonArray = JSONArray(json)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            val word = obj.getString("word")
            val outcome = try {
                com.kenyancharades.domain.model.WordOutcome.valueOf(obj.getString("outcome"))
            } catch (e: Exception) {
                com.kenyancharades.domain.model.WordOutcome.SKIPPED
            }
            list.add(WordAttempt(word, outcome))
        }
    } catch (e: Exception) {
        // Return empty list on parse error
    }
    return list
}

fun RoundEntity.toDomain(): RoundRecord {
    val wordsAttempted = parseWordsAttemptedJson(wordsAttemptedJson)
    return RoundRecord(
        roundId = roundId,
        matchId = matchId,
        teamName = teamName,
        correct = correct,
        wrong = wrong,
        skipped = skipped,
        nearHits = nearHits,
        longestStreak = longestStreak,
        pointsEarned = pointsEarned,
        stealEarned = stealEarned,
        roundDurationSeconds = roundDurationSeconds,
        wordsAttempted = wordsAttempted
    )
}

fun MatchEntity.toDomain(): Match = Match(
    matchId = matchId,
    startTime = startTime,
    endTime = endTime,
    winningTeam = winningTeam,
    gameMode = gameMode,
    difficulty = Difficulty.valueOf(difficulty),
    teams = parseTeamsJson(teamsJson)
)

private fun parseTeamsJson(json: String): List<String> {
    if (json.isBlank()) return emptyList()
    return try {
        val jsonArray = org.json.JSONArray(json)
        (0 until jsonArray.length()).map { jsonArray.getString(it) }
    } catch (e: Exception) {
        emptyList()
    }
}