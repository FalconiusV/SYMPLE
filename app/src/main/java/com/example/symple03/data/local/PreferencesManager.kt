package com.example.symple03.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "symple_preferences")

@Singleton
class PreferencesManager @Inject constructor(
    private val context: Context
) {
    companion object {
        val KEY_USERNAME = stringPreferencesKey("username")
        val KEY_NOTIFICATION_HOUR = intPreferencesKey("notification_hour")
        val KEY_NOTIFICATION_MINUTE = intPreferencesKey("notification_minute")
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_AVERAGE_CYCLE_LENGTH = intPreferencesKey("average_cycle_length")
    }

    val username: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_USERNAME] ?: ""
    }

    val notificationHour: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_NOTIFICATION_HOUR] ?: 9
    }

    val notificationMinute: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_NOTIFICATION_MINUTE] ?: 0
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val averageCycleLength: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_AVERAGE_CYCLE_LENGTH] ?: 28
    }

    suspend fun setUsername(name: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_USERNAME] = name
        }
    }

    suspend fun setNotificationTime(hour: Int, minute: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NOTIFICATION_HOUR] = hour
            prefs[KEY_NOTIFICATION_MINUTE] = minute
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setAverageCycleLength(length: Int) {
        context.dataStore.edit { prefs ->
            prefs[KEY_AVERAGE_CYCLE_LENGTH] = length
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
