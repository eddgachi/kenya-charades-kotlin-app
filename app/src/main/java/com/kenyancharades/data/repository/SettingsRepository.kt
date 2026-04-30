package com.kenyancharades.data.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    // Tilt
    fun getTiltThreshold(): Flow<Float>
    suspend fun setTiltThreshold(value: Float)

    // Timer
    fun getTimerDuration(): Flow<Int>
    suspend fun setTimerDuration(seconds: Int)

    // Penalties
    fun isWrongPenaltyEnabled(): Flow<Boolean>
    suspend fun setWrongPenaltyEnabled(enabled: Boolean)
    fun isSkipPenaltyEnabled(): Flow<Boolean>
    suspend fun setSkipPenaltyEnabled(enabled: Boolean)
    fun getSkipPenaltySeconds(): Flow<Int>
    suspend fun setSkipPenaltySeconds(seconds: Int)

    // Steal
    fun isStealEnabled(): Flow<Boolean>
    suspend fun setStealEnabled(enabled: Boolean)
    fun getStealTimerDuration(): Flow<Int>
    suspend fun setStealTimerDuration(seconds: Int)

    // Audio & Haptics
    fun isSoundEnabled(): Flow<Boolean>
    suspend fun setSoundEnabled(enabled: Boolean)
    fun getSoundVolume(): Flow<Int>  // 0-100
    suspend fun setSoundVolume(volume: Int)
    fun isVibrationEnabled(): Flow<Boolean>
    suspend fun setVibrationEnabled(enabled: Boolean)

    // Display
    fun getWordFontSize(): Flow<Int>  // sp
    suspend fun setWordFontSize(size: Int)
    fun isKeepScreenOn(): Flow<Boolean>
    suspend fun setKeepScreenOn(enabled: Boolean)

    // Tutorial
    fun hasCompletedTutorial(): Flow<Boolean>
    suspend fun setTutorialCompleted(completed: Boolean)
}