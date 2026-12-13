package com.cephe.app.data.repository

import com.cephe.app.data.dto.ForecastResponseDto
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.ModelHourlySeries
import com.cephe.app.domain.model.WeatherLocation
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import javax.inject.Inject
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull

/**
 * Open-Meteo çoklu model yanıtındaki `<değişken>_<model>` sonekli alanları
 * temiz domain modellerine dönüştüren tek sınıf.
 */
class ForecastMapper @Inject constructor() {

    fun map(
        dto: ForecastResponseDto,
        location: WeatherLocation,
        requestedModels: List<WeatherModel>,
        fetchedAtEpochMillis: Long = System.currentTimeMillis(),
        isFromCache: Boolean = false,
    ): ForecastBundle {
        val hourly = dto.hourly
        val times = extractStringList(hourly, KEY_TIME)
        val allowUnsuffixedFallback = requestedModels.size == 1

        val seriesByModel = LinkedHashMap<WeatherModel, ModelHourlySeries>(requestedModels.size)
        for (model in requestedModels) {
            seriesByModel[model] = ModelHourlySeries(
                model = model,
                temperaturesC = extractDoubleList(
                    hourly = hourly,
                    variable = WeatherVariable.TEMPERATURE,
                    model = model,
                    expectedSize = times.size,
                    allowUnsuffixedFallback = allowUnsuffixedFallback,
                ),
                precipitationMm = extractDoubleList(
                    hourly = hourly,
                    variable = WeatherVariable.PRECIPITATION,
                    model = model,
                    expectedSize = times.size,
                    allowUnsuffixedFallback = allowUnsuffixedFallback,
                ),
                snowfallCm = extractDoubleList(
                    hourly = hourly,
                    variable = WeatherVariable.SNOWFALL,
                    model = model,
                    expectedSize = times.size,
                    allowUnsuffixedFallback = allowUnsuffixedFallback,
                ),
                windSpeedKmh = extractDoubleList(
                    hourly = hourly,
                    variable = WeatherVariable.WIND_SPEED,
                    model = model,
                    expectedSize = times.size,
                    allowUnsuffixedFallback = allowUnsuffixedFallback,
                ),
                windGustsKmh = extractDoubleList(
                    hourly = hourly,
                    variable = WeatherVariable.WIND_GUSTS,
                    model = model,
                    expectedSize = times.size,
                    allowUnsuffixedFallback = allowUnsuffixedFallback,
                ),
                pressureHpa = extractDoubleList(
                    hourly = hourly,
                    variable = WeatherVariable.PRESSURE,
                    model = model,
                    expectedSize = times.size,
                    allowUnsuffixedFallback = allowUnsuffixedFallback,
                ),
            )
        }

        return ForecastBundle(
            location = location,
            timezone = dto.timezone,
            hourlyTimesIso = times,
            seriesByModel = seriesByModel,
            fetchedAtEpochMillis = fetchedAtEpochMillis,
            isFromCache = isFromCache,
        )
    }

    private fun extractStringList(hourly: JsonObject, key: String): List<String> {
        val array = hourly[key] as? JsonArray ?: return emptyList()
        return array.mapNotNull { element ->
            if (element is JsonNull) null else (element as? JsonPrimitive)?.contentOrNull
        }
    }

    private fun extractDoubleList(
        hourly: JsonObject,
        variable: WeatherVariable,
        model: WeatherModel,
        expectedSize: Int,
        allowUnsuffixedFallback: Boolean,
    ): List<Double?> {
        val suffixedKey = "${variable.apiKey}_${model.apiId}"
        val array = (hourly[suffixedKey] as? JsonArray)
            ?: if (allowUnsuffixedFallback) hourly[variable.apiKey] as? JsonArray else null

        if (array == null) {
            return List(expectedSize) { null }
        }

        val parsed = array.map { element ->
            if (element is JsonNull) null else (element as? JsonPrimitive)?.doubleOrNull
        }

        return when {
            expectedSize == 0 -> parsed
            parsed.size == expectedSize -> parsed
            parsed.size > expectedSize -> parsed.subList(0, expectedSize)
            else -> parsed + List(expectedSize - parsed.size) { null }
        }
    }

    private companion object {
        const val KEY_TIME = "time"
    }
}
