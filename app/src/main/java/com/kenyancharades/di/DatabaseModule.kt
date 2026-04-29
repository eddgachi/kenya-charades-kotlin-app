package com.kenyancharades.di

import android.content.Context
import androidx.room.Room
import com.kenyancharades.data.local.AppDatabase
import com.kenyancharades.data.local.WordSeed
import com.kenyancharades.data.local.dao.MatchDao
import com.kenyancharades.data.local.dao.WordDao
import com.kenyancharades.data.repository.WordRepository
import com.kenyancharades.data.repository.WordRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "kenyan_charades.db"
        ).build()
    }

    @Provides
    fun provideWordDao(db: AppDatabase): WordDao = db.wordDao()

    @Provides
    fun provideMatchDao(db: AppDatabase): MatchDao = db.matchDao()

    @Provides
    @Singleton
    fun provideWordSeed(@ApplicationContext context: Context, wordDao: WordDao): WordSeed {
        return WordSeed(context, wordDao)
    }

    @Provides
    @Singleton
    fun provideWordRepository(repo: WordRepositoryImpl): WordRepository = repo
}