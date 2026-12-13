package com.cephe.app.domain.model

enum class TemperatureUnit(val symbol: String) {
    CELSIUS("°C"),
    FAHRENHEIT("°F");

    fun convert(celsius: Double): Double = when (this) {
        CELSIUS -> celsius
        FAHRENHEIT -> (celsius * 9.0 / 5.0) + 32.0
    }
}

enum class WindSpeedUnit(val symbol: String) {
    KMH("km/sa"),
    MS("m/s"),
    KNOT("kt");

    fun convert(kmh: Double): Double = when (this) {
        KMH -> kmh
        MS -> kmh / 3.6
        KNOT -> kmh / 1.852
    }
}

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

data class UserPreferences(
    val activeModels: Set<WeatherModel> = WeatherModel.ALL_MODELS.toSet(),
    val temperatureUnit: TemperatureUnit = TemperatureUnit.CELSIUS,
    val windSpeedUnit: WindSpeedUnit = WindSpeedUnit.KMH,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)
