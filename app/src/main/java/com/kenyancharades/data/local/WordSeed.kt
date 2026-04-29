package com.kenyancharades.data.local

import android.content.Context
import com.kenyancharades.data.local.dao.WordDao
import com.kenyancharades.data.local.entity.WordEntity
import org.json.JSONArray

class WordSeed(private val context: Context, private val wordDao: WordDao) {
    suspend fun seedIfNeeded() {
        if (wordDao.getWordCount() == 0) {
            val jsonString =
                context.assets.open("kenyan_words.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            val words = mutableListOf<WordEntity>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                words.add(
                    WordEntity(
                        text = obj.getString("text"),
                        category = obj.getString("category"),
                        pack = obj.getString("pack"),
                        difficulty = obj.getString("difficulty"),
                        wordCount = obj.getInt("wordCount"),
                        isCustom = false,
                        timesPlayed = 0,
                        timesCorrect = 0
                    )
                )
            }
            wordDao.insertAll(words)
        }
    }
}