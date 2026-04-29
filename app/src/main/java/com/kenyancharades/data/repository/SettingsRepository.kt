package com.kenyancharades.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface SettingsRepository {
    fun getTiltThreshold(): Flow<Float>
    suspend fun setTiltThreshold(value: Float)
    fun getTimerDuration(): Int  // default 60
    suspend fun setTimerDuration(seconds: Int)
    fun isStealEnabled(): Boolean
    suspend fun setStealEnabled(enabled: Boolean)
    fun getStealTimerDuration(): Int  // default 10
}

