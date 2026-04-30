package com.kenyancharades.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kenyancharades.data.local.entity.WordEntity

@Dao
interface WordDao {
    @Query("SELECT * FROM words WHERE category = :category AND difficulty = :difficulty ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomWords(category: String, difficulty: String, limit: Int): List<WordEntity>

    @Query("SELECT * FROM words WHERE isCustom = 1 AND (:category = '' OR category = :category) ORDER BY text ASC")
    suspend fun getCustomWords(category: String = ""): List<WordEntity>

    @Insert
    suspend fun insertAll(words: List<WordEntity>)

    @Insert
    suspend fun insert(word: WordEntity): Long

    @Query("DELETE FROM words WHERE id = :wordId AND isCustom = 1")
    suspend fun deleteCustomWord(wordId: Int)

    @Query("SELECT COUNT(*) FROM words")
    suspend fun getWordCount(): Int

    @Query("UPDATE words SET timesPlayed = timesPlayed + 1, timesCorrect = timesCorrect + :wasCorrect WHERE id = :wordId")
    suspend fun updateStats(wordId: Int, wasCorrect: Boolean)
}