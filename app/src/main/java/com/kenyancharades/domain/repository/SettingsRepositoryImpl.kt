package com.kenyancharades.domain.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import com.kenyancharades.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {
    companion object {
        private val TILT_THRESHOLD = floatPreferencesKey("tilt_threshold")
    }

    override fun getTiltThreshold(): Flow<Float> = dataStore.data.map { prefs ->
        prefs[TILT_THRESHOLD] ?: 22f
    }

    override suspend fun setTiltThreshold(value: Float) {
        dataStore.edit { prefs ->
            prefs[TILT_THRESHOLD] = value
        }
    }

    override fun getTimerDuration(): Int {
        TODO("Not yet implemented")
    }

    override suspend fun setTimerDuration(seconds: Int) {
        TODO("Not yet implemented")
    }

    override fun isStealEnabled(): Boolean {
        TODO("Not yet implemented")
    }

    override suspend fun setStealEnabled(enabled: Boolean) {
        TODO("Not yet implemented")
    }

    override fun getStealTimerDuration(): Int {
        TODO("Not yet implemented")
    }
}