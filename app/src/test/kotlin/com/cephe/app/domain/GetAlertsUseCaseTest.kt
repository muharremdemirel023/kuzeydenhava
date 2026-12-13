package com.cephe.app.domain

import com.cephe.app.domain.model.AlertCategory
import com.cephe.app.domain.model.AlertSeverity
import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.ModelHourlySeries
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.usecase.GetAlertsUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetAlertsUseCaseTest {

    private val useCase = GetAlertsUseCase()

    @Test
    fun `detects freeze and high wind alerts correctly`() {
        val bundle = ForecastBundle(
            location = DefaultLocations.ISTANBUL,
            timezone = "Europe/Istanbul",
            hourlyTimesIso = listOf("2026-12-12T00:00", "2026-12-12T01:00"),
            seriesByModel = mapOf(
                WeatherModel.ECMWF_IFS to ModelHourlySeries(
                    model = WeatherModel.ECMWF_IFS,
                    temperaturesC = listOf(-6.0, 10.0),
                    precipitationMm = listOf(0.0, 0.0),
                    snowfallCm = listOf(0.0, 0.0),
                    windSpeedKmh = listOf(20.0, 25.0),
                    windGustsKmh = listOf(70.0, 30.0),
                    pressureHpa = listOf(1013.0, 1013.0),
                ),
            ),
            fetchedAtEpochMillis = 0L,
        )

        val alerts = useCase(bundle = bundle, activeModels = listOf(WeatherModel.ECMWF_IFS))

        assertTrue(alerts.any { it.severity == AlertSeverity.HIGH && it.category == AlertCategory.EXTREME_WEATHER })
        val freezeAlert = alerts.first { it.id == "freeze_high_0" }
        assertEquals("2026-12-12T00:00", freezeAlert.timeIso)
        val windAlert = alerts.first { it.id == "wind_high_0" }
        assertEquals("2026-12-12T00:00", windAlert.timeIso)
    }

    @Test
    fun `detects model divergence when standard deviation is high`() {
        val bundle = ForecastBundle(
            location = DefaultLocations.ISTANBUL,
            timezone = "Europe/Istanbul",
            hourlyTimesIso = listOf("2026-12-12T12:00"),
            seriesByModel = mapOf(
                WeatherModel.ECMWF_IFS to ModelHourlySeries(
                    model = WeatherModel.ECMWF_IFS,
                    temperaturesC = listOf(5.0),
                    precipitationMm = listOf(0.0),
                    snowfallCm = listOf(0.0),
                    windSpeedKmh = listOf(10.0),
                    windGustsKmh = listOf(20.0),
                    pressureHpa = listOf(1013.0),
                ),
                WeatherModel.GFS to ModelHourlySeries(
                    model = WeatherModel.GFS,
                    temperaturesC = listOf(16.0),
                    precipitationMm = listOf(0.0),
                    snowfallCm = listOf(0.0),
                    windSpeedKmh = listOf(10.0),
                    windGustsKmh = listOf(20.0),
                    pressureHpa = listOf(1013.0),
                ),
            ),
            fetchedAtEpochMillis = 0L,
        )

        val alerts = useCase(
            bundle = bundle,
            activeModels = listOf(WeatherModel.ECMWF_IFS, WeatherModel.GFS),
        )

        assertTrue(alerts.any { it.category == AlertCategory.MODEL_DIVERGENCE })
    }
}
