package com.kenyancharades.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String,
    val pack: String,
    val difficulty: String,   // store as string: "EASY", etc.
    val wordCount: Int,
    val isCustom: Boolean,
    val timesPlayed: Int,
    val timesCorrect: Int
)