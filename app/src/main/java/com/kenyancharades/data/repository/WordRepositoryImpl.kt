package com.kenyancharades.data.repository

import com.kenyancharades.data.local.dao.WordDao
import com.kenyancharades.data.local.entity.WordEntity
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.Word
import javax.inject.Inject

interface WordRepository {
    suspend fun getRandomWords(category: String, difficulty: Difficulty, limit: Int): List<Word>
    suspend fun recordWordOutcome(wordId: Int, wasCorrect: Boolean)
}

class WordRepositoryImpl @Inject constructor(
    private val wordDao: WordDao
) : WordRepository {
    override suspend fun getRandomWords(
        category: String,
        difficulty: Difficulty,
        limit: Int
    ): List<Word> {
        return wordDao.getRandomWords(category, difficulty.name, limit).map { it.toDomain() }
    }

    override suspend fun recordWordOutcome(wordId: Int, wasCorrect: Boolean) {
        wordDao.updateStats(wordId, wasCorrect)
    }
}

fun WordEntity.toDomain(): Word = Word(
    id = id,
    text = text,
    category = category,
    pack = pack,
    difficulty = Difficulty.valueOf(difficulty),
    wordCount = wordCount,
    isCustom = isCustom,
    timesPlayed = timesPlayed,
    timesCorrect = timesCorrect
)