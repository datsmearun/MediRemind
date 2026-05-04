package com.mediremind.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mediremind_prefs")

@Singleton
class AppPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_NOTIFICATION_SOUND = booleanPreferencesKey("notification_sound")
        val KEY_DND_OVERRIDE = booleanPreferencesKey("dnd_override")
        val KEY_BATTERY_PROMPT_SHOWN = booleanPreferencesKey("battery_prompt_shown")
    }

    val language: Flow<String> = context.dataStore.data.map { it[KEY_LANGUAGE] ?: "English" }
    val notificationSound: Flow<Boolean> = context.dataStore.data.map { it[KEY_NOTIFICATION_SOUND] ?: true }
    val dndOverride: Flow<Boolean> = context.dataStore.data.map { it[KEY_DND_OVERRIDE] ?: false }
    val batteryPromptShown: Flow<Boolean> = context.dataStore.data.map { it[KEY_BATTERY_PROMPT_SHOWN] ?: false }

    suspend fun setLanguage(lang: String) {
        context.dataStore.edit { it[KEY_LANGUAGE] = lang }
    }

    suspend fun setNotificationSound(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATION_SOUND] = enabled }
    }

    suspend fun setDndOverride(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DND_OVERRIDE] = enabled }
    }

    suspend fun setBatteryPromptShown(shown: Boolean) {
        context.dataStore.edit { it[KEY_BATTERY_PROMPT_SHOWN] = shown }
    }
}
