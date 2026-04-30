package com.kenyancharades.di

import android.content.Context
import android.hardware.SensorManager
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.kenyancharades.data.local.AppDatabase
import com.kenyancharades.data.local.WordSeed
import com.kenyancharades.data.local.dao.MatchDao
import com.kenyancharades.data.local.dao.WordDao
import com.kenyancharades.data.repository.*
import com.kenyancharades.utils.TiltDetector
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "charades_prefs")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "kenyan_charades.db"
        ).fallbackToDestructiveMigration().build()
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

    @Provides
    @Singleton
    fun provideMatchRepository(repo: MatchRepositoryImpl): MatchRepository = repo

    @Provides
    @Singleton
    fun provideTeamRepository(repo: TeamRepositoryImpl): TeamRepository = repo

    @Provides
    @Singleton
    fun provideSettingsRepository(repo: SettingsRepositoryImpl): SettingsRepository = repo

    @Provides
    @Singleton
    fun provideSensorManager(@ApplicationContext context: Context): SensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    @Provides
    @Singleton
    fun provideTiltDetector(sensorManager: SensorManager): TiltDetector {
        return TiltDetector(sensorManager)
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        context.dataStore

    @Provides
    @Singleton
    fun provideBackgroundScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
}
