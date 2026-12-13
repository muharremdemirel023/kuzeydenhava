package com.cephe.app.domain.model

data class WeatherLocation(
    val id: Long = 0L,
    val remoteId: Long? = null,
    val name: String,
    val region: String = "",
    val country: String = "",
    val latitude: Double,
    val longitude: Double,
)

object DefaultLocations {
    val ISTANBUL = WeatherLocation(
        id = 1L,
        remoteId = 745044L,
        name = "İstanbul",
        region = "İstanbul",
        country = "Türkiye",
        latitude = 41.0082,
        longitude = 28.9784,
    )
}

data class ModelHourlySeries(
    val model: WeatherModel,
    val temperaturesC: List<Double?>,
    val precipitationMm: List<Double?>,
    val snowfallCm: List<Double?>,
    val windSpeedKmh: List<Double?>,
    val windGustsKmh: List<Double?>,
    val pressureHpa: List<Double?>,
) {
    fun valuesFor(variable: WeatherVariable): List<Double?> = when (variable) {
        WeatherVariable.TEMPERATURE -> temperaturesC
        WeatherVariable.PRECIPITATION -> precipitationMm
        WeatherVariable.SNOWFALL -> snowfallCm
        WeatherVariable.WIND_SPEED -> windSpeedKmh
        WeatherVariable.WIND_GUSTS -> windGustsKmh
        WeatherVariable.PRESSURE -> pressureHpa
    }
}

data class ForecastBundle(
    val location: WeatherLocation,
    val timezone: String,
    val hourlyTimesIso: List<String>,
    val seriesByModel: Map<WeatherModel, ModelHourlySeries>,
    val fetchedAtEpochMillis: Long,
    val isFromCache: Boolean = false,
)
