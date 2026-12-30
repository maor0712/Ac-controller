package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ir.AcMode
import com.example.ir.AcProtocol
import com.example.ir.AcState
import com.example.ir.AppLanguage
import com.example.ir.FanSpeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.acDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "tadiran_ir_preferences"
)

data class PersistedRemoteSettings(
    val acState: AcState,
    val language: AppLanguage?
)

interface RemoteSettingsStorage {
    val settingsFlow: Flow<PersistedRemoteSettings>
    suspend fun saveAcState(state: AcState)
    suspend fun saveLanguage(language: AppLanguage)
}

class AcPreferencesRepository(
    context: Context
) : RemoteSettingsStorage {

    private val dataStore = context.applicationContext.acDataStore

    override val settingsFlow: Flow<PersistedRemoteSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val protocol = AcProtocol.fromId(prefs[KEY_PROTOCOL])
            val temp = (prefs[KEY_TEMPERATURE] ?: AcState.DEFAULT_TEMP)
                .coerceIn(AcState.MIN_TEMP, AcState.MAX_TEMP)
            val mode = AcMode.fromId(prefs[KEY_MODE])
            val fanSpeed = FanSpeed.fromId(prefs[KEY_FAN_SPEED])
            val swing = prefs[KEY_SWING] ?: false
            val power = prefs[KEY_POWER] ?: false
            val language = AppLanguage.fromCode(prefs[KEY_LANGUAGE])

            PersistedRemoteSettings(
                acState = AcState(
                    power = power,
                    temperature = temp,
                    mode = mode,
                    fanSpeed = fanSpeed,
                    swing = swing,
                    protocol = protocol
                ),
                language = language
            )
        }

    override suspend fun saveAcState(state: AcState) {
        dataStore.edit { prefs ->
            prefs[KEY_PROTOCOL] = state.protocol.id
            prefs[KEY_TEMPERATURE] = state.clampedTemp
            prefs[KEY_MODE] = state.mode.id
            prefs[KEY_FAN_SPEED] = state.fanSpeed.id
            prefs[KEY_SWING] = state.swing
            prefs[KEY_POWER] = state.power
        }
    }

    override suspend fun saveLanguage(language: AppLanguage) {
        dataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.code
        }
    }

    private companion object {
        val KEY_PROTOCOL = stringPreferencesKey("selected_protocol")
        val KEY_TEMPERATURE = intPreferencesKey("target_temperature")
        val KEY_MODE = stringPreferencesKey("selected_mode")
        val KEY_FAN_SPEED = stringPreferencesKey("fan_speed")
        val KEY_SWING = booleanPreferencesKey("swing_enabled")
        val KEY_POWER = booleanPreferencesKey("power_state")
        val KEY_LANGUAGE = stringPreferencesKey("ui_language")
    }
}
