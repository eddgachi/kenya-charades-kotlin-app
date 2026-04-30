package com.kenyancharades.data.repository

import com.kenyancharades.data.local.dao.WordDao
import com.kenyancharades.data.local.entity.WordEntity
import com.kenyancharades.domain.model.Difficulty
import com.kenyancharades.domain.model.Word
import javax.inject.Inject

interface WordRepository {
    suspend fun getRandomWords(category: String, difficulty: Difficulty, limit: Int): List<Word>
    suspend fun getCustomWords(): List<Word>
    suspend fun addCustomWord(text: String, category: String, difficulty: Difficulty, wordCount: Int): Long
    suspend fun deleteCustomWord(wordId: Int)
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

    override suspend fun getCustomWords(): List<Word> {
        return wordDao.getCustomWords().map { it.toDomain() }
    }

    override suspend fun addCustomWord(text: String, category: String, difficulty: Difficulty, wordCount: Int): Long {
        return wordDao.insert(
            WordEntity(
                text = text,
                category = category,
                pack = "CUSTOM",
                difficulty = difficulty.name,
                wordCount = wordCount,
                isCustom = true,
                timesPlayed = 0,
                timesCorrect = 0
            )
        )
    }

    override suspend fun deleteCustomWord(wordId: Int) {
        wordDao.deleteCustomWord(wordId)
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