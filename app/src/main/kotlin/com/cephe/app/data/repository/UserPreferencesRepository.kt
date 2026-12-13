package com.cephe.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cephe.app.domain.model.TemperatureUnit
import com.cephe.app.domain.model.ThemeMode
import com.cephe.app.domain.model.UserPreferences
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WindSpeedUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

interface UserPreferencesRepository {
    fun observeUserPreferences(): Flow<UserPreferences>
    suspend fun updateActiveModels(models: Set<WeatherModel>)
    suspend fun updateTemperatureUnit(unit: TemperatureUnit)
    suspend fun updateWindSpeedUnit(unit: WindSpeedUnit)
    suspend fun updateThemeMode(themeMode: ThemeMode)
}

@Singleton
class DataStoreUserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : UserPreferencesRepository {

    override fun observeUserPreferences(): Flow<UserPreferences> =
        context.dataStore.data.map { preferences ->
            val modelApiIds = preferences[KEY_ACTIVE_MODELS] ?: WeatherModel.ALL_MODELS.map { it.apiId }.toSet()
            val activeModels = modelApiIds.mapNotNull { apiId ->
                WeatherModel.ALL_MODELS.firstOrNull { it.apiId == apiId }
            }.toSet().ifEmpty { WeatherModel.ALL_MODELS.toSet() }

            val tempUnitStr = preferences[KEY_TEMP_UNIT]
            val tempUnit = TemperatureUnit.entries.firstOrNull { it.name == tempUnitStr } ?: TemperatureUnit.CELSIUS

            val windUnitStr = preferences[KEY_WIND_UNIT]
            val windUnit = WindSpeedUnit.entries.firstOrNull { it.name == windUnitStr } ?: WindSpeedUnit.KMH

            val themeStr = preferences[KEY_THEME_MODE]
            val themeMode = ThemeMode.entries.firstOrNull { it.name == themeStr } ?: ThemeMode.SYSTEM

            UserPreferences(
                activeModels = activeModels,
                temperatureUnit = tempUnit,
                windSpeedUnit = windUnit,
                themeMode = themeMode,
            )
        }

    override suspend fun updateActiveModels(models: Set<WeatherModel>) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ACTIVE_MODELS] = models.map { it.apiId }.toSet()
        }
    }

    override suspend fun updateTemperatureUnit(unit: TemperatureUnit) {
        context.dataStore.edit { preferences ->
            preferences[KEY_TEMP_UNIT] = unit.name
        }
    }

    override suspend fun updateWindSpeedUnit(unit: WindSpeedUnit) {
        context.dataStore.edit { preferences ->
            preferences[KEY_WIND_UNIT] = unit.name
        }
    }

    override suspend fun updateThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = themeMode.name
        }
    }

    private companion object {
        val KEY_ACTIVE_MODELS = stringSetPreferencesKey("active_models")
        val KEY_TEMP_UNIT = stringPreferencesKey("temperature_unit")
        val KEY_WIND_UNIT = stringPreferencesKey("wind_speed_unit")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
    }
}
