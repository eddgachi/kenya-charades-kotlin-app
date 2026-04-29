package com.kenyancharades.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.kenyancharades.data.local.dao.MatchDao
import com.kenyancharades.data.local.dao.WordDao
import com.kenyancharades.data.local.entity.MatchEntity
import com.kenyancharades.data.local.entity.RoundEntity
import com.kenyancharades.data.local.entity.WordEntity
import com.kenyancharades.domain.model.Difficulty

@Database(
    entities = [WordEntity::class, MatchEntity::class, RoundEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun matchDao(): MatchDao
}

class Converters {
    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty): String = difficulty.name

    @TypeConverter
    fun toDifficulty(difficulty: String): Difficulty = Difficulty.valueOf(difficulty)
}