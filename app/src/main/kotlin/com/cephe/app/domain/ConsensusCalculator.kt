package com.cephe.app.domain

import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import javax.inject.Inject
import kotlin.math.roundToInt
import kotlin.math.sqrt

enum class ConsensusLevel {
    HIGH,
    MEDIUM,
    LOW,
}

data class HourlyConsensusPoint(
    val minValue: Double?,
    val maxValue: Double?,
    val meanValue: Double?,
    val stdDev: Double?,
    val normalizedDeviation: Double?,
)

sealed interface ConsensusResult {
    data object Unavailable : ConsensusResult

    data class Calculated(
        val level: ConsensusLevel,
        val scorePercent: Int,
        val averageStdDev: Double,
        val averageNormalizedDeviation: Double,
        val hourlyPoints: List<HourlyConsensusPoint>,
    ) : ConsensusResult
}

/**
 * Hava modellerinin saatlik değerleri arasındaki uzlaşıyı hesaplayan saf Kotlin sınıfı.
 * Her zaman adımında açık modellerin standart sapmasını alır, değişkene göre
 * normalleştirir ve ortalama sapmayı üç kademeye böler.
 */
class ConsensusCalculator @Inject constructor() {

    fun calculate(
        bundle: ForecastBundle,
        variable: WeatherVariable,
        activeModels: List<WeatherModel>,
    ): ConsensusResult {
        val totalHours = bundle.hourlyTimesIso.size
        val seriesValues = activeModels.mapNotNull { model ->
            bundle.seriesByModel[model]?.valuesFor(variable)
        }

        if (activeModels.size < MIN_MODELS_FOR_CONSENSUS || seriesValues.size < MIN_MODELS_FOR_CONSENSUS || totalHours == 0) {
            return ConsensusResult.Unavailable
        }

        val maxDeviation = maxStdDevFor(variable)
        val hourlyPoints = ArrayList<HourlyConsensusPoint>(totalHours)
        var normalizedSum = 0.0
        var stdDevSum = 0.0
        var validHourCount = 0

        for (hourIndex in 0 until totalHours) {
            val valuesAtHour = seriesValues.mapNotNull { list -> list.getOrNull(hourIndex) }
            if (valuesAtHour.isEmpty()) {
                hourlyPoints.add(
                    HourlyConsensusPoint(
                        minValue = null,
                        maxValue = null,
                        meanValue = null,
                        stdDev = null,
                        normalizedDeviation = null,
                    ),
                )
                continue
            }

            val minVal = valuesAtHour.min()
            val maxVal = valuesAtHour.max()
            val meanVal = valuesAtHour.average()

            if (valuesAtHour.size < MIN_MODELS_FOR_CONSENSUS) {
                hourlyPoints.add(
                    HourlyConsensusPoint(
                        minValue = minVal,
                        maxValue = maxVal,
                        meanValue = meanVal,
                        stdDev = null,
                        normalizedDeviation = null,
                    ),
                )
                continue
            }

            val variance = valuesAtHour.sumOf { value ->
                val diff = value - meanVal
                diff * diff
            } / valuesAtHour.size
            val stdDev = sqrt(variance)
            val normalized = (stdDev / maxDeviation).coerceIn(0.0, 1.0)

            stdDevSum += stdDev
            normalizedSum += normalized
            validHourCount++

            hourlyPoints.add(
                HourlyConsensusPoint(
                    minValue = minVal,
                    maxValue = maxVal,
                    meanValue = meanVal,
                    stdDev = stdDev,
                    normalizedDeviation = normalized,
                ),
            )
        }

        if (validHourCount == 0) {
            return ConsensusResult.Unavailable
        }

        val averageStdDev = stdDevSum / validHourCount
        val averageNormalized = normalizedSum / validHourCount
        val scorePercent = ((1.0 - averageNormalized) * 100.0).roundToInt().coerceIn(0, 100)
        val level = when {
            averageNormalized <= HIGH_CONSENSUS_MAX_NORMALIZED_DEVIATION -> ConsensusLevel.HIGH
            averageNormalized <= MEDIUM_CONSENSUS_MAX_NORMALIZED_DEVIATION -> ConsensusLevel.MEDIUM
            else -> ConsensusLevel.LOW
        }

        return ConsensusResult.Calculated(
            level = level,
            scorePercent = scorePercent,
            averageStdDev = averageStdDev,
            averageNormalizedDeviation = averageNormalized,
            hourlyPoints = hourlyPoints,
        )
    }

    private fun maxStdDevFor(variable: WeatherVariable): Double = when (variable) {
        WeatherVariable.TEMPERATURE -> MAX_STD_DEV_TEMPERATURE_C
        WeatherVariable.PRECIPITATION -> MAX_STD_DEV_PRECIPITATION_MM
        WeatherVariable.SNOWFALL -> MAX_STD_DEV_SNOWFALL_CM
        WeatherVariable.WIND_SPEED -> MAX_STD_DEV_WIND_SPEED_KMH
        WeatherVariable.WIND_GUSTS -> MAX_STD_DEV_WIND_GUSTS_KMH
        WeatherVariable.PRESSURE -> MAX_STD_DEV_PRESSURE_HPA
    }

    companion object {
        const val MIN_MODELS_FOR_CONSENSUS = 2

        // Değişken bazlı üst standart sapma referansları (0..üst değer aralığında normalleştirilir)
        const val MAX_STD_DEV_TEMPERATURE_C = 5.0
        const val MAX_STD_DEV_PRECIPITATION_MM = 3.0
        const val MAX_STD_DEV_SNOWFALL_CM = 2.0
        const val MAX_STD_DEV_WIND_SPEED_KMH = 12.0
        const val MAX_STD_DEV_WIND_GUSTS_KMH = 18.0
        const val MAX_STD_DEV_PRESSURE_HPA = 5.0

        // Normalleştirilmiş ortalama sapma kademe eşikleri
        const val HIGH_CONSENSUS_MAX_NORMALIZED_DEVIATION = 0.28
        const val MEDIUM_CONSENSUS_MAX_NORMALIZED_DEVIATION = 0.58
    }
}
