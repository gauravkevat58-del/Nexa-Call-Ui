package com.nexa.callui.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexaSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "nexa_call_ui_settings"
)

data class NexaSettings(
    val keepGameInForeground: Boolean = true,
    val floatingIncomingOverlay: Boolean = true,
    val floatingReturnPill: Boolean = true,
    val dialpadHaptics: Boolean = true
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val KEEP_GAME_IN_FOREGROUND = booleanPreferencesKey("keep_game_in_foreground")
        val FLOATING_INCOMING_OVERLAY = booleanPreferencesKey("floating_incoming_overlay")
        val FLOATING_RETURN_PILL = booleanPreferencesKey("floating_return_pill")
        val DIALPAD_HAPTICS = booleanPreferencesKey("dialpad_haptics")
    }

    val settingsFlow: Flow<NexaSettings> = context.nexaSettingsDataStore.data.map { prefs ->
        NexaSettings(
            keepGameInForeground = prefs[Keys.KEEP_GAME_IN_FOREGROUND] ?: true,
            floatingIncomingOverlay = prefs[Keys.FLOATING_INCOMING_OVERLAY] ?: true,
            floatingReturnPill = prefs[Keys.FLOATING_RETURN_PILL] ?: true,
            dialpadHaptics = prefs[Keys.DIALPAD_HAPTICS] ?: true
        )
    }

    suspend fun setKeepGameInForeground(enabled: Boolean) {
        context.nexaSettingsDataStore.edit { it[Keys.KEEP_GAME_IN_FOREGROUND] = enabled }
    }

    suspend fun setFloatingIncomingOverlay(enabled: Boolean) {
        context.nexaSettingsDataStore.edit { it[Keys.FLOATING_INCOMING_OVERLAY] = enabled }
    }

    suspend fun setFloatingReturnPill(enabled: Boolean) {
        context.nexaSettingsDataStore.edit { it[Keys.FLOATING_RETURN_PILL] = enabled }
    }

    suspend fun setDialpadHaptics(enabled: Boolean) {
        context.nexaSettingsDataStore.edit { it[Keys.DIALPAD_HAPTICS] = enabled }
    }
}
