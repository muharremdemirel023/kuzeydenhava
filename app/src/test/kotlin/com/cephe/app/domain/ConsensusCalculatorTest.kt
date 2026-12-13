package com.cephe.app.domain

import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.ModelHourlySeries
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ConsensusCalculatorTest {

    private val calculator = ConsensusCalculator()

    @Test
    fun `identical values across models yield HIGH consensus and 100 score`() {
        val temps = listOf(10.0, 11.0, 12.0, 13.0)
        val bundle = createBundle(
            timesCount = 4,
            tempSeries = mapOf(
                WeatherModel.ECMWF_IFS to temps,
                WeatherModel.ECMWF_AIFS to temps,
                WeatherModel.GFS to temps,
                WeatherModel.ICON to temps,
            ),
        )

        val result = calculator.calculate(
            bundle = bundle,
            variable = WeatherVariable.TEMPERATURE,
            activeModels = WeatherModel.ALL_MODELS,
        )

        assertTrue(result is ConsensusResult.Calculated)
        val calculated = result as ConsensusResult.Calculated
        assertEquals(ConsensusLevel.HIGH, calculated.level)
        assertEquals(100, calculated.scorePercent)
        assertEquals(0.0, calculated.averageStdDev, 1e-6)
    }

    @Test
    fun `strongly diverging model temperatures yield LOW consensus`() {
        val bundle = createBundle(
            timesCount = 3,
            tempSeries = mapOf(
                WeatherModel.ECMWF_IFS to listOf(2.0, 3.0, 4.0),
                WeatherModel.ECMWF_AIFS to listOf(12.0, 13.0, 14.0),
                WeatherModel.GFS to listOf(18.0, 19.0, 20.0),
                WeatherModel.ICON to listOf(8.0, 9.0, 10.0),
            ),
        )

        val result = calculator.calculate(
            bundle = bundle,
            variable = WeatherVariable.TEMPERATURE,
            activeModels = WeatherModel.ALL_MODELS,
        )

        assertTrue(result is ConsensusResult.Calculated)
        val calculated = result as ConsensusResult.Calculated
        assertEquals(ConsensusLevel.LOW, calculated.level)
        assertEquals(0, calculated.scorePercent)
    }

    @Test
    fun `moderate model divergence yields MEDIUM consensus`() {
        // Ortalama ~10.0, değerler [8.0, 12.0] -> stdDev = 2.0 -> 2.0 / 5.0 = 0.40 (MEDIUM)
        val bundle = createBundle(
            timesCount = 2,
            tempSeries = mapOf(
                WeatherModel.ECMWF_IFS to listOf(8.0, 8.0),
                WeatherModel.GFS to listOf(12.0, 12.0),
            ),
        )

        val result = calculator.calculate(
            bundle = bundle,
            variable = WeatherVariable.TEMPERATURE,
            activeModels = listOf(WeatherModel.ECMWF_IFS, WeatherModel.GFS),
        )

        assertTrue(result is ConsensusResult.Calculated)
        val calculated = result as ConsensusResult.Calculated
        assertEquals(ConsensusLevel.MEDIUM, calculated.level)
        assertEquals(60, calculated.scorePercent)
        assertEquals(2.0, calculated.averageStdDev, 1e-6)
    }

    @Test
    fun `single active model returns Unavailable`() {
        val bundle = createBundle(
            timesCount = 3,
            tempSeries = mapOf(
                WeatherModel.ECMWF_IFS to listOf(10.0, 11.0, 12.0),
                WeatherModel.GFS to listOf(15.0, 16.0, 17.0),
            ),
        )

        val result = calculator.calculate(
            bundle = bundle,
            variable = WeatherVariable.TEMPERATURE,
            activeModels = listOf(WeatherModel.ECMWF_IFS),
        )

        assertEquals(ConsensusResult.Unavailable, result)
    }

    @Test
    fun `handles trailing nulls gracefully and computes min max band`() {
        val bundle = createBundle(
            timesCount = 3,
            tempSeries = mapOf(
                WeatherModel.ECMWF_IFS to listOf(10.0, 12.0, 14.0),
                WeatherModel.ICON to listOf(11.0, 13.0, null),
            ),
        )

        val result = calculator.calculate(
            bundle = bundle,
            variable = WeatherVariable.TEMPERATURE,
            activeModels = listOf(WeatherModel.ECMWF_IFS, WeatherModel.ICON),
        )

        assertTrue(result is ConsensusResult.Calculated)
        val calculated = result as ConsensusResult.Calculated
        assertEquals(3, calculated.hourlyPoints.size)
        assertEquals(10.0, calculated.hourlyPoints[0].minValue!!, 1e-6)
        assertEquals(11.0, calculated.hourlyPoints[0].maxValue!!, 1e-6)
        assertEquals(14.0, calculated.hourlyPoints[2].minValue!!, 1e-6)
        assertEquals(14.0, calculated.hourlyPoints[2].maxValue!!, 1e-6)
        assertNull(calculated.hourlyPoints[2].stdDev)
    }

    private fun createBundle(
        timesCount: Int,
        tempSeries: Map<WeatherModel, List<Double?>>,
    ): ForecastBundle {
        val times = List(timesCount) { idx ->
            "2026-12-12T${idx.toString().padStart(2, '0')}:00"
        }
        val seriesByModel = tempSeries.mapValues { (model, temps) ->
            ModelHourlySeries(
                model = model,
                temperaturesC = temps,
                precipitationMm = List(timesCount) { 0.0 },
                snowfallCm = List(timesCount) { 0.0 },
                windSpeedKmh = List(timesCount) { 10.0 },
                windGustsKmh = List(timesCount) { 20.0 },
                pressureHpa = List(timesCount) { 1013.0 },
            )
        }
        return ForecastBundle(
            location = DefaultLocations.ISTANBUL,
            timezone = "Europe/Istanbul",
            hourlyTimesIso = times,
            seriesByModel = seriesByModel,
            fetchedAtEpochMillis = 0L,
        )
    }
}
