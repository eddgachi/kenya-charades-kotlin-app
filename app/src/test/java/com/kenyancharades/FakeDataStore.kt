package com.kenyancharades

import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * A fake DataStore for testing that stores preferences in-memory.
 */
class FakeDataStore : DataStore<Preferences> {
    private val preferences = MutableStateFlow(emptyPreferences())

    override val data: Flow<Preferences> = preferences

    override suspend fun <T> update(
        transform: suspend (t: Preferences) -> Preferences
    ): T {
        val newPrefs = transform(preferences.value)
        preferences.value = newPrefs
        @Suppress("UNCHECKED_CAST")
        return newPrefs as T
    }
}
