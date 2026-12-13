package com.cephe.app.data.repository

import com.cephe.app.domain.model.ActiveAlert
import com.cephe.app.domain.model.AlertRule
import com.cephe.app.domain.model.AppSettingsData
import com.cephe.app.domain.model.ExploreData
import com.cephe.app.domain.model.ForecastSummary
import com.cephe.app.domain.model.HourlyForecastRow
import com.cephe.app.domain.model.ModelComparisonData
import com.cephe.app.domain.model.Place
import com.cephe.app.domain.model.RadarFrameData
import com.cephe.app.domain.model.RouteForecastData
import com.cephe.app.domain.model.TodayWeather
import kotlinx.coroutines.flow.Flow

interface KuzeydenRepository {
    fun getSelectedPlace(): Flow<Place>
    fun getSavedPlaces(): Flow<List<Place>>
    suspend fun selectPlace(placeId: String)
    suspend fun addPlace(name: String, district: String, city: String)
    suspend fun deletePlace(placeId: String)

    fun getTodayWeather(placeId: String): Flow<TodayWeather>
    fun getDailyForecast(placeId: String): Flow<ForecastSummary>
    fun getHourlyForecast(placeId: String, dayTab: String): Flow<List<HourlyForecastRow>>
    fun getModelComparison(placeId: String): Flow<ModelComparisonData>

    fun getActiveAlerts(placeId: String): Flow<List<ActiveAlert>>
    fun getAlertRules(placeId: String): Flow<List<AlertRule>>
    suspend fun toggleAlertRule(ruleId: String, isEnabled: Boolean)
    suspend fun saveAlertRule(rule: AlertRule)

    fun getRadarFrame(layer: String, timeOffset: Int): Flow<RadarFrameData>
    fun getRouteForecast(start: String, end: String, mode: String): Flow<RouteForecastData>
    fun getExploreData(filter: String): Flow<ExploreData>

    fun getAppSettings(): Flow<AppSettingsData>
    suspend fun updateAppSettings(settings: AppSettingsData)
}
