package com.example.opios.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("settings")

class PreferencesManager(private val context: Context) {

    companion object {
        private val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
    }

    suspend fun saveLastSyncTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[LAST_SYNC_TIME] = time
        }
    }

    fun getLastSyncTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[LAST_SYNC_TIME] ?: 0L
        }
    }

    // Универсальный метод для проверки, прошло ли больше N миллисекунд
    suspend fun isSyncExpired(expiryMillis: Long): Boolean {
        val lastSync = getLastSyncTime().firstOrNull() ?: 0L
        return System.currentTimeMillis() - lastSync > expiryMillis
    }
}