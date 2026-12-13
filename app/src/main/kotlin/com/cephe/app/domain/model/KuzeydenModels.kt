package com.cephe.app.domain.model

data class Place(
    val id: String,
    val name: String,
    val district: String,
    val city: String,
    val temp: Int,
    val isSelected: Boolean = false,
    val latitude: Double = 41.0,
    val longitude: Double = 29.0,
)

data class HourlyStripItem(
    val label: String,      // "Şimdi", "15.00"
    val timeKey: String,    // "14:00"
    val temp: Int,          // 8
    val tempDisplay: String,// "8°"
    val isSelected: Boolean = false,
)

data class TodayWeather(
    val placeName: String = "Samandıra",
    val headerLabel: String = "İSTANBUL • 13 ARALIK",
    val currentTemp: Int = 8,
    val conditionText: String = "Çok bulutlu",
    val feelsLikeTemp: Int = 6,
    val rainMessage: String = "Yağmur 14.30 gibi başlayabilir",
    val hourlyStrip: List<HourlyStripItem> = emptyList(),
    val selectedTimeKey: String = "14:00",
    val windSpeedKmh: Int = 18,
    val windDirection: String = "K",
    val windGustKmh: Int = 32,
    val humidityPct: Int = 82,
    val pressureHpa: Int = 1014,
    val visibilityKm: Int = 8,
    val uvIndex: Int = 1,
    val pm25: Int = 8,
    val groundTempC: Int = 9,
    val lastUpdated: String = "13.55",
)

data class DailyRowItem(
    val dayName: String,     // "Bugün", "Pzt", "Sal"
    val lowTemp: Int,
    val highTemp: Int,
    val rainChancePct: Int,
    val conditionText: String,
    val isHighestRain: Boolean = false,
)

data class ForecastSummary(
    val placeName: String = "Samandıra",
    val summaryMessage: String = "En fazla yağış salı günü bekleniyor.",
    val days: List<DailyRowItem> = emptyList(),
)

data class HourlyForecastRow(
    val hourLabel: String,   // "14.00"
    val tempDisplay: String, // "8°"
    val tempVal: Int,
    val rainDisplay: String, // "1,2 mm"
    val rainValMm: Double,
    val windDisplay: String, // "17 km/sa K"
    val isSelected: Boolean = false,
)

data class ModelComparisonData(
    val placeName: String = "Samandıra",
    val subtitle: String = "Samandıra • Bugün",
    val hours: List<String> = listOf("14.00", "15.00", "16.00", "17.00", "18.00", "19.00"),
    val ecmwfValues: List<Double> = listOf(0.0, 1.2, 2.1, 0.8, 0.0, 0.0),
    val gfsValues: List<Double> = listOf(0.0, 0.4, 1.3, 1.9, 0.5, 0.0),
    val peakMessage: String = "ECMWF 16.00, GFS 17.00 için en yüksek değeri veriyor. Arada bir saat fark var.",
    val modelRunInfo: String = "Model başlangıcı 13 Ara • 06 UTC",
    val timezoneInfo: String = "Grafik saatleri Türkiye saati",
)

data class AlertRule(
    val id: String,
    val title: String,
    val subtitle: String,
    val isEnabled: Boolean,
)

data class ActiveAlert(
    val id: String,
    val title: String,
    val locationTime: String,
    val description: String,
)

data class RadarSpot(
    val xRatio: Float,
    val yRatio: Float,
    val intensity: Float, // 0.0 - 1.0 (mavi -> yeşil -> sarı -> kırmızı)
)

data class RadarFrameData(
    val timeLabel: String = "14.30 • +30 dk",
    val layerType: String = "Yağış",
    val scaleLabel: String = "Hafif ... Kuvvetli",
    val spots: List<RadarSpot> = emptyList(),
    val isPlaying: Boolean = false,
)

data class RouteWaypoint(
    val locationName: String,
    val condition: String,
    val time: String,
)

data class RouteForecastData(
    val startPlace: String = "Samandıra",
    val endPlace: String = "Dudullu OSB",
    val departureTime: String = "Bugün 14.15",
    val transportMode: String = "Otomobil",
    val waypoints: List<RouteWaypoint> = emptyList(),
    val note: String = "Geçiş saatleri tahminidir.",
)

data class ExploreItem(
    val rank: Int,
    val city: String,
    val rainDisplay: String,
    val rainValMm: Int,
    val isHighlighted: Boolean = false,
)

data class ExploreData(
    val title: String = "Günlük toplam yağış mm",
    val subtitle: String = "Türkiye • Bugün",
    val items: List<ExploreItem> = emptyList(),
    val recordsTitle: String = "İstanbul rekorları",
)

data class AppSettingsData(
    val profile: String = "Yolcu",
    val tempUnit: String = "°C",
    val windUnit: String = "km/sa",
    val lang: String = "Türkçe",
    val theme: String = "Koyu",
    val reduceMotion: Boolean = true,
    val locationMode: String = "Manuel",
    val notificationsEnabled: Boolean = true,
)
