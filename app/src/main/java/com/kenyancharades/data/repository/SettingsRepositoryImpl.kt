package com.kenyancharades.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    companion object {
        private val TILT_THRESHOLD        = floatPreferencesKey("tilt_threshold")
        private val TIMER_DURATION        = intPreferencesKey("timer_duration")
        private val WRONG_PENALTY_ENABLED = booleanPreferencesKey("wrong_penalty_enabled")
        private val SKIP_PENALTY_ENABLED  = booleanPreferencesKey("skip_penalty_enabled")
        private val SKIP_PENALTY_SECONDS  = intPreferencesKey("skip_penalty_seconds")
        private val STEAL_ENABLED         = booleanPreferencesKey("steal_enabled")
        private val STEAL_TIMER_DURATION  = intPreferencesKey("steal_timer_duration")
        private val SOUND_ENABLED         = booleanPreferencesKey("sound_enabled")
        private val SOUND_VOLUME          = intPreferencesKey("sound_volume")
        private val VIBRATION_ENABLED     = booleanPreferencesKey("vibration_enabled")
        private val WORD_FONT_SIZE        = intPreferencesKey("word_font_size")
        private val KEEP_SCREEN_ON        = booleanPreferencesKey("keep_screen_on")
        private val TUTORIAL_COMPLETED    = booleanPreferencesKey("tutorial_completed")
    }

    // Tilt
    override fun getTiltThreshold(): Flow<Float> = dataStore.data.map { it[TILT_THRESHOLD] ?: 22f }
    override suspend fun setTiltThreshold(value: Float) { dataStore.edit { it[TILT_THRESHOLD] = value } }

    // Timer
    override fun getTimerDuration(): Flow<Int> = dataStore.data.map { it[TIMER_DURATION] ?: 60 }
    override suspend fun setTimerDuration(seconds: Int) { dataStore.edit { it[TIMER_DURATION] = seconds } }

    // Penalties
    override fun isWrongPenaltyEnabled(): Flow<Boolean> = dataStore.data.map { it[WRONG_PENALTY_ENABLED] ?: false }
    override suspend fun setWrongPenaltyEnabled(enabled: Boolean) { dataStore.edit { it[WRONG_PENALTY_ENABLED] = enabled } }

    override fun isSkipPenaltyEnabled(): Flow<Boolean> = dataStore.data.map { it[SKIP_PENALTY_ENABLED] ?: false }
    override suspend fun setSkipPenaltyEnabled(enabled: Boolean) { dataStore.edit { it[SKIP_PENALTY_ENABLED] = enabled } }

    override fun getSkipPenaltySeconds(): Flow<Int> = dataStore.data.map { it[SKIP_PENALTY_SECONDS] ?: 5 }
    override suspend fun setSkipPenaltySeconds(seconds: Int) { dataStore.edit { it[SKIP_PENALTY_SECONDS] = seconds } }

    // Steal
    override fun isStealEnabled(): Flow<Boolean> = dataStore.data.map { it[STEAL_ENABLED] ?: true }
    override suspend fun setStealEnabled(enabled: Boolean) { dataStore.edit { it[STEAL_ENABLED] = enabled } }

    override fun getStealTimerDuration(): Flow<Int> = dataStore.data.map { it[STEAL_TIMER_DURATION] ?: 10 }
    override suspend fun setStealTimerDuration(seconds: Int) { dataStore.edit { it[STEAL_TIMER_DURATION] = seconds } }

    // Audio & Haptics
    override fun isSoundEnabled(): Flow<Boolean> = dataStore.data.map { it[SOUND_ENABLED] ?: true }
    override suspend fun setSoundEnabled(enabled: Boolean) { dataStore.edit { it[SOUND_ENABLED] = enabled } }

    override fun getSoundVolume(): Flow<Int> = dataStore.data.map { it[SOUND_VOLUME] ?: 80 }
    override suspend fun setSoundVolume(volume: Int) { dataStore.edit { it[SOUND_VOLUME] = volume } }

    override fun isVibrationEnabled(): Flow<Boolean> = dataStore.data.map { it[VIBRATION_ENABLED] ?: true }
    override suspend fun setVibrationEnabled(enabled: Boolean) { dataStore.edit { it[VIBRATION_ENABLED] = enabled } }

    // Display
    override fun getWordFontSize(): Flow<Int> = dataStore.data.map { it[WORD_FONT_SIZE] ?: 32 }
    override suspend fun setWordFontSize(size: Int) { dataStore.edit { it[WORD_FONT_SIZE] = size } }

    override fun isKeepScreenOn(): Flow<Boolean> = dataStore.data.map { it[KEEP_SCREEN_ON] ?: true }
    override suspend fun setKeepScreenOn(enabled: Boolean) { dataStore.edit { it[KEEP_SCREEN_ON] = enabled } }

    // Tutorial
    override fun hasCompletedTutorial(): Flow<Boolean> = dataStore.data.map { it[TUTORIAL_COMPLETED] ?: false }
    override suspend fun setTutorialCompleted(completed: Boolean) { dataStore.edit { it[TUTORIAL_COMPLETED] = completed } }
}
