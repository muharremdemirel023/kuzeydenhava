package com.cephe.app.data.fake

import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.ActiveAlert
import com.cephe.app.domain.model.AlertRule
import com.cephe.app.domain.model.AppSettingsData
import com.cephe.app.domain.model.DailyRowItem
import com.cephe.app.domain.model.ExploreData
import com.cephe.app.domain.model.ExploreItem
import com.cephe.app.domain.model.ForecastSummary
import com.cephe.app.domain.model.HourlyForecastRow
import com.cephe.app.domain.model.HourlyStripItem
import com.cephe.app.domain.model.ModelComparisonData
import com.cephe.app.domain.model.Place
import com.cephe.app.domain.model.RadarFrameData
import com.cephe.app.domain.model.RadarSpot
import com.cephe.app.domain.model.RouteForecastData
import com.cephe.app.domain.model.RouteWaypoint
import com.cephe.app.domain.model.TodayWeather
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

@Singleton
class FakeKuzeydenRepository @Inject constructor() : KuzeydenRepository {

    private val savedPlacesState = MutableStateFlow(
        listOf(
            Place("1", "Samandıra", "Sancaktepe", "İstanbul", 8, isSelected = true),
            Place("2", "Dudullu OSB", "Ümraniye", "İstanbul", 9, isSelected = false),
            Place("3", "Yenikent", "Sincan", "Ankara", 3, isSelected = false),
        ),
    )

    private val alertRulesState = MutableStateFlow(
        listOf(
            AlertRule("r1", "Yağış", "30 dakika önce", isEnabled = true),
            AlertRule("r2", "Yıldırım", "Yakın çevre", isEnabled = true),
            AlertRule("r3", "Gece donu", "Kapalı", isEnabled = false),
            AlertRule("r4", "Sabah özeti", "08.00", isEnabled = true),
        ),
    )

    private val settingsState = MutableStateFlow(AppSettingsData())

    override fun getSelectedPlace(): Flow<Place> {
        return savedPlacesState.map { list ->
            list.firstOrNull { it.isSelected } ?: list.first()
        }
    }

    override fun getSavedPlaces(): Flow<List<Place>> = savedPlacesState.asStateFlow()

    override suspend fun selectPlace(placeId: String) {
        savedPlacesState.value = savedPlacesState.value.map { place ->
            place.copy(isSelected = place.id == placeId)
        }
    }

    override suspend fun addPlace(name: String, district: String, city: String) {
        val newId = (savedPlacesState.value.size + 1).toString()
        val newPlace = Place(newId, name, district, city, 10, isSelected = false)
        savedPlacesState.value = savedPlacesState.value + newPlace
    }

    override suspend fun deletePlace(placeId: String) {
        savedPlacesState.value = savedPlacesState.value.filterNot { it.id == placeId }
    }

    override fun getTodayWeather(placeId: String): Flow<TodayWeather> {
        return savedPlacesState.map { list ->
            val place = list.firstOrNull { it.id == placeId } ?: list.first()
            TodayWeather(
                placeName = place.name,
                headerLabel = "${place.city.uppercase()} • 13 ARALIK",
                currentTemp = place.temp,
                conditionText = "Çok bulutlu",
                feelsLikeTemp = place.temp - 2,
                rainMessage = "Yağmur 14.30 gibi başlayabilir / Radarda izle",
                hourlyStrip = listOf(
                    HourlyStripItem("Şimdi", "14:00", place.temp, "${place.temp}°", isSelected = true),
                    HourlyStripItem("15.00", "15:00", place.temp, "${place.temp}°", isSelected = false),
                    HourlyStripItem("16.00", "16:00", place.temp - 1, "${place.temp - 1}°", isSelected = false),
                    HourlyStripItem("17.00", "17:00", place.temp - 1, "${place.temp - 1}°", isSelected = false),
                    HourlyStripItem("18.00", "18:00", place.temp - 2, "${place.temp - 2}°", isSelected = false),
                ),
                selectedTimeKey = "14:00",
                windSpeedKmh = 18,
                windDirection = "K",
                windGustKmh = 32,
                humidityPct = 82,
                pressureHpa = 1014,
                visibilityKm = 8,
                uvIndex = 1,
                pm25 = 8,
                groundTempC = place.temp + 1,
                lastUpdated = "13.55",
            )
        }
    }

    override fun getDailyForecast(placeId: String): Flow<ForecastSummary> {
        return savedPlacesState.map { list ->
            val place = list.firstOrNull { it.id == placeId } ?: list.first()
            ForecastSummary(
                placeName = place.name,
                summaryMessage = "En fazla yağış salı günü bekleniyor.",
                days = listOf(
                    DailyRowItem("Bugün", 5, 9, 80, "Çok bulutlu", isHighestRain = false),
                    DailyRowItem("Pzt", 4, 7, 40, "Parçalı bulutlu", isHighestRain = false),
                    DailyRowItem("Sal", 5, 11, 90, "Kuvvetli yağmur", isHighestRain = true),
                    DailyRowItem("Çar", 7, 12, 60, "Sağanak yağışlı", isHighestRain = false),
                    DailyRowItem("Per", 5, 10, 10, "Bulutlu", isHighestRain = false),
                    DailyRowItem("Cum", 4, 9, 30, "Parçalı bulutlu", isHighestRain = false),
                    DailyRowItem("Cmt", 5, 10, 20, "Açık", isHighestRain = false),
                ),
            )
        }
    }

    override fun getHourlyForecast(placeId: String, dayTab: String): Flow<List<HourlyForecastRow>> {
        return MutableStateFlow(
            listOf(
                HourlyForecastRow("14.00", "8°", 8, "0 mm", 0.0, "18 km/sa K", isSelected = true),
                HourlyForecastRow("15.00", "8°", 8, "1,2 mm", 1.2, "17 km/sa K", isSelected = false),
                HourlyForecastRow("16.00", "7°", 7, "2,1 mm", 2.1, "16 km/sa K", isSelected = false),
                HourlyForecastRow("17.00", "7°", 7, "0,8 mm", 0.8, "15 km/sa K", isSelected = false),
                HourlyForecastRow("18.00", "6°", 6, "0 mm", 0.0, "14 km/sa K", isSelected = false),
                HourlyForecastRow("19.00", "6°", 6, "0 mm", 0.0, "13 km/sa K", isSelected = false),
                HourlyForecastRow("20.00", "6°", 6, "0 mm", 0.0, "12 km/sa K", isSelected = false),
                HourlyForecastRow("21.00", "5°", 5, "0 mm", 0.0, "11 km/sa K", isSelected = false),
            ),
        ).asStateFlow()
    }

    override fun getModelComparison(placeId: String): Flow<ModelComparisonData> {
        return savedPlacesState.map { list ->
            val place = list.firstOrNull { it.id == placeId } ?: list.first()
            val ecmwf = listOf(0.0, 1.2, 2.1, 0.8, 0.0, 0.0)
            val gfs = listOf(0.0, 0.4, 1.3, 1.9, 0.5, 0.0)
            val hours = listOf("14.00", "15.00", "16.00", "17.00", "18.00", "19.00")

            val ecmwfPeakIndex = ecmwf.indexOf(ecmwf.maxOrNull() ?: 0.0)
            val gfsPeakIndex = gfs.indexOf(gfs.maxOrNull() ?: 0.0)
            val ecmwfPeakTime = hours.getOrElse(ecmwfPeakIndex) { "16.00" }
            val gfsPeakTime = hours.getOrElse(gfsPeakIndex) { "17.00" }

            val peakMessage = "ECMWF $ecmwfPeakTime, GFS $gfsPeakTime için en yüksek değeri veriyor. Arada bir saat fark var."

            ModelComparisonData(
                placeName = place.name,
                subtitle = "${place.name} • Bugün",
                hours = hours,
                ecmwfValues = ecmwf,
                gfsValues = gfs,
                peakMessage = peakMessage,
                modelRunInfo = "Model başlangıcı 13 Ara • 06 UTC",
                timezoneInfo = "Grafik saatleri Türkiye saati",
            )
        }
    }

    override fun getActiveAlerts(placeId: String): Flow<List<ActiveAlert>> {
        return savedPlacesState.map { list ->
            val place = list.firstOrNull { it.id == placeId } ?: list.first()
            listOf(
                ActiveAlert(
                    id = "a1",
                    title = "Yağmur yaklaşıyor",
                    locationTime = "${place.name} • 14.30–17.30",
                    description = "Hafif yağmur bekleniyor.",
                ),
            )
        }
    }

    override fun getAlertRules(placeId: String): Flow<List<AlertRule>> = alertRulesState.asStateFlow()

    override suspend fun toggleAlertRule(ruleId: String, isEnabled: Boolean) {
        alertRulesState.value = alertRulesState.value.map { rule ->
            if (rule.id == ruleId) rule.copy(isEnabled = isEnabled) else rule
        }
    }

    override suspend fun saveAlertRule(rule: AlertRule) {
        alertRulesState.value = alertRulesState.value + rule
    }

    override fun getRadarFrame(layer: String, timeOffset: Int): Flow<RadarFrameData> {
        return MutableStateFlow(
            RadarFrameData(
                timeLabel = "14.30 • +30 dk",
                layerType = layer,
                scaleLabel = "Hafif ... Kuvvetli",
                spots = listOf(
                    RadarSpot(0.35f, 0.45f, 0.4f),
                    RadarSpot(0.50f, 0.50f, 0.75f),
                    RadarSpot(0.65f, 0.55f, 0.9f),
                    RadarSpot(0.70f, 0.60f, 0.6f),
                ),
            ),
        ).asStateFlow()
    }

    override fun getRouteForecast(start: String, end: String, mode: String): Flow<RouteForecastData> {
        return MutableStateFlow(
            RouteForecastData(
                startPlace = start.ifEmpty { "Samandıra" },
                endPlace = end.ifEmpty { "Dudullu OSB" },
                departureTime = "Bugün 14.15",
                transportMode = mode.ifEmpty { "Otomobil" },
                waypoints = listOf(
                    RouteWaypoint("Samandıra", "Çok bulutlu", "14.15"),
                    RouteWaypoint("Sarıgazi", "Hafif yağmur", "14.30"),
                    RouteWaypoint("Dudullu OSB", "Yağmur", "14.45"),
                ),
                note = "Geçiş saatleri tahminidir.",
            ),
        ).asStateFlow()
    }

    override fun getExploreData(filter: String): Flow<ExploreData> {
        return MutableStateFlow(
            ExploreData(
                title = "Günlük toplam yağış mm",
                subtitle = "Türkiye • Bugün",
                items = listOf(
                    ExploreItem(1, "Rize", "28 mm", 28),
                    ExploreItem(2, "Trabzon", "25 mm", 25),
                    ExploreItem(3, "Giresun", "23 mm", 23),
                    ExploreItem(4, "Ordu", "19 mm", 19),
                    ExploreItem(5, "İstanbul", "16 mm", 16, isHighlighted = true),
                    ExploreItem(6, "Kocaeli", "12 mm", 12),
                    ExploreItem(7, "Bursa", "10 mm", 10),
                ),
                recordsTitle = "İstanbul rekorları",
            ),
        ).asStateFlow()
    }

    override fun getAppSettings(): Flow<AppSettingsData> = settingsState.asStateFlow()

    override suspend fun updateAppSettings(settings: AppSettingsData) {
        settingsState.value = settings
    }
}
