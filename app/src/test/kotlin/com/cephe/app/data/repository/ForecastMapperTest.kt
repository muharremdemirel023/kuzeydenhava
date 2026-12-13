package com.cephe.app.data.repository

import com.cephe.app.data.dto.ForecastResponseDto
import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.WeatherModel
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ForecastMapperTest {

    private val json = Json { ignoreUnknownKeys = true }
    private val mapper = ForecastMapper()

    @Test
    fun `maps suffixed multi-model hourly fields and preserves nulls`() {
        val rawJson = """
            {
              "latitude": 41.0,
              "longitude": 29.0,
              "timezone": "Europe/Istanbul",
              "utc_offset_seconds": 10800,
              "hourly": {
                "time": ["2026-12-12T00:00", "2026-12-12T01:00", "2026-12-12T02:00"],
                "temperature_2m_ecmwf_ifs": [11.1, 11.0, 11.1],
                "temperature_2m_gfs_seamless": [10.0, 9.8, 9.8],
                "temperature_2m_icon_seamless": [10.7, 10.9, null],
                "precipitation_ecmwf_ifs": [0.0, 0.1, 0.2],
                "precipitation_gfs_seamless": [0.0, 0.0, 0.0],
                "precipitation_icon_seamless": [0.0, 0.0, null]
              }
            }
        """.trimIndent()

        val dto = json.decodeFromString<ForecastResponseDto>(rawJson)
        val bundle = mapper.map(
            dto = dto,
            location = DefaultLocations.ISTANBUL,
            requestedModels = WeatherModel.INITIAL_THREE,
            fetchedAtEpochMillis = 123456L,
        )

        assertEquals("Europe/Istanbul", bundle.timezone)
        assertEquals(3, bundle.hourlyTimesIso.size)
        assertEquals(
            listOf(11.1, 11.0, 11.1),
            bundle.seriesByModel[WeatherModel.ECMWF_IFS]?.temperaturesC,
        )
        assertEquals(
            listOf(10.0, 9.8, 9.8),
            bundle.seriesByModel[WeatherModel.GFS]?.temperaturesC,
        )
        val iconTemps = bundle.seriesByModel[WeatherModel.ICON]?.temperaturesC
        assertEquals(10.7, iconTemps?.get(0))
        assertEquals(10.9, iconTemps?.get(1))
        assertNull(iconTemps?.get(2))
        assertEquals(listOf(null, null, null), bundle.seriesByModel[WeatherModel.ECMWF_IFS]?.windGustsKmh)
    }
}
