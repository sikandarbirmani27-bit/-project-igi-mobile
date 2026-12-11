package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.igiDataStore: DataStore<Preferences> by preferencesDataStore(name = "igi_tactical_prefs")

data class TacticalPreferences(
    val completedMissions: Set<Int> = emptySet(),
    val bestTimesSec: Map<Int, Int> = emptyMap(),
    val aimSensitivity: Float = 1.0f,
    val aimAssistEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
)

class ProgressRepository(private val context: Context) {
    private val keySensitivity = floatPreferencesKey("aim_sensitivity")
    private val keyAimAssist = booleanPreferencesKey("aim_assist")
    private val keySoundEnabled = booleanPreferencesKey("sound_enabled")

    private fun keyMissionDone(id: Int) = booleanPreferencesKey("mission_done_$id")
    private fun keyMissionTime(id: Int) = intPreferencesKey("mission_best_time_$id")

    val preferencesFlow: Flow<TacticalPreferences> = context.igiDataStore.data.map { prefs ->
        val completed = mutableSetOf<Int>()
        val times = mutableMapOf<Int, Int>()
        for (id in 1..14) {
            if (prefs[keyMissionDone(id)] == true) completed.add(id)
            prefs[keyMissionTime(id)]?.let { times[id] = it }
        }
        TacticalPreferences(
            completedMissions = completed,
            bestTimesSec = times,
            aimSensitivity = prefs[keySensitivity] ?: 1.0f,
            aimAssistEnabled = prefs[keyAimAssist] ?: true,
            soundEnabled = prefs[keySoundEnabled] ?: true,
        )
    }

    suspend fun recordMissionVictory(missionId: Int, elapsedSeconds: Int) {
        context.igiDataStore.edit { prefs ->
            prefs[keyMissionDone(missionId)] = true
            val existing = prefs[keyMissionTime(missionId)]
            if (existing == null || elapsedSeconds < existing) {
                prefs[keyMissionTime(missionId)] = elapsedSeconds
            }
        }
    }

    suspend fun updateSettings(sensitivity: Float, aimAssist: Boolean, soundEnabled: Boolean) {
        context.igiDataStore.edit { prefs ->
            prefs[keySensitivity] = sensitivity.coerceIn(0.4f, 2.2f)
            prefs[keyAimAssist] = aimAssist
            prefs[keySoundEnabled] = soundEnabled
        }
    }
}
