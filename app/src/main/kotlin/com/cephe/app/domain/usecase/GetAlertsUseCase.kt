package com.cephe.app.domain.usecase

import com.cephe.app.R
import com.cephe.app.domain.model.AlertCategory
import com.cephe.app.domain.model.AlertSeverity
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.WeatherAlert
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import javax.inject.Inject
import kotlin.math.pow
import kotlin.math.sqrt

class GetAlertsUseCase @Inject constructor() {

    operator fun invoke(
        bundle: ForecastBundle,
        activeModels: List<WeatherModel>,
    ): List<WeatherAlert> {
        if (bundle.hourlyTimesIso.isEmpty() || activeModels.isEmpty()) return emptyList()

        val alerts = mutableListOf<WeatherAlert>()
        val times = bundle.hourlyTimesIso

        for (i in times.indices) {
            val timeIso = times[i]

            // 1. Temperature extremes across models
            val temps = activeModels.mapNotNull { model ->
                bundle.seriesByModel[model]?.temperaturesC?.getOrNull(i)
            }
            if (temps.isNotEmpty()) {
                val minTemp = temps.minOrNull()!!
                val maxTemp = temps.maxOrNull()!!

                if (minTemp <= -5.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "freeze_high_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.HIGH,
                            description = "Kuvvetli don ve buzlanma riski tespit edildi.",
                            timeIso = timeIso,
                            variable = WeatherVariable.TEMPERATURE,
                            valueDisplay = "En düşük: ${String.format("%.1f", minTemp)} °C",
                        ),
                    )
                } else if (minTemp <= 0.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "freeze_medium_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.MEDIUM,
                            description = "Hafif don sıcaklıkları bekleniyor.",
                            timeIso = timeIso,
                            variable = WeatherVariable.TEMPERATURE,
                            valueDisplay = "Sıcaklık: ${String.format("%.1f", minTemp)} °C",
                        ),
                    )
                }

                if (maxTemp >= 35.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "heat_high_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.HIGH,
                            description = "Aşırı yüksek sıcaklık uyarısı.",
                            timeIso = timeIso,
                            variable = WeatherVariable.TEMPERATURE,
                            valueDisplay = "En yüksek: ${String.format("%.1f", maxTemp)} °C",
                        ),
                    )
                }

                // Model divergence for Temperature
                if (temps.size >= 2) {
                    val avg = temps.average()
                    val stdDev = sqrt(temps.sumOf { (it - avg).pow(2.0) } / temps.size)
                    if (stdDev >= 3.5) {
                        alerts.add(
                            WeatherAlert(
                                id = "temp_div_$i",
                                titleResId = R.string.alerts_category_consensus,
                                category = AlertCategory.MODEL_DIVERGENCE,
                                severity = AlertSeverity.HIGH,
                                description = "Modeller arasında ciddi sıcaklık farkı (±${String.format("%.1f", stdDev)} °C) var.",
                                timeIso = timeIso,
                                variable = WeatherVariable.TEMPERATURE,
                                valueDisplay = "Model aralığı: ${String.format("%.1f", minTemp)} – ${String.format("%.1f", maxTemp)} °C",
                            ),
                        )
                    } else if (stdDev >= 2.0) {
                        alerts.add(
                            WeatherAlert(
                                id = "temp_div_med_$i",
                                titleResId = R.string.alerts_category_consensus,
                                category = AlertCategory.MODEL_DIVERGENCE,
                                severity = AlertSeverity.MEDIUM,
                                description = "Modeller arasında belirgin sıcaklık ayrışması mevcut.",
                                timeIso = timeIso,
                                variable = WeatherVariable.TEMPERATURE,
                                valueDisplay = "Ort. Sapma: ±${String.format("%.1f", stdDev)} °C",
                            ),
                        )
                    }
                }
            }

            // 2. Wind & Gust Extremes
            val windGusts = activeModels.mapNotNull { model ->
                bundle.seriesByModel[model]?.windGustsKmh?.getOrNull(i)
            }
            if (windGusts.isNotEmpty()) {
                val maxGust = windGusts.maxOrNull()!!
                if (maxGust >= 65.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "wind_high_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.HIGH,
                            description = "Fırtına düzeyinde şiddetli rüzgâr hamlesi riski.",
                            timeIso = timeIso,
                            variable = WeatherVariable.WIND_GUSTS,
                            valueDisplay = "Max hamle: ${String.format("%.1f", maxGust)} km/sa",
                        ),
                    )
                } else if (maxGust >= 45.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "wind_med_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.MEDIUM,
                            description = "Kuvvetli rüzgâr hamlesi bekleniyor.",
                            timeIso = timeIso,
                            variable = WeatherVariable.WIND_GUSTS,
                            valueDisplay = "Hamle: ${String.format("%.1f", maxGust)} km/sa",
                        ),
                    )
                }
            }

            // 3. Heavy Rain Extremes
            val precip = activeModels.mapNotNull { model ->
                bundle.seriesByModel[model]?.precipitationMm?.getOrNull(i)
            }
            if (precip.isNotEmpty()) {
                val maxPrecip = precip.maxOrNull()!!
                if (maxPrecip >= 10.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "rain_high_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.HIGH,
                            description = "Şiddetli yağış ve su baskını riski.",
                            timeIso = timeIso,
                            variable = WeatherVariable.PRECIPITATION,
                            valueDisplay = "Yağış miktarı: ${String.format("%.1f", maxPrecip)} mm/sa",
                        ),
                    )
                } else if (maxPrecip >= 4.0) {
                    alerts.add(
                        WeatherAlert(
                            id = "rain_med_$i",
                            titleResId = R.string.alerts_category_extreme,
                            category = AlertCategory.EXTREME_WEATHER,
                            severity = AlertSeverity.MEDIUM,
                            description = "Orta şiddette sağanak yağış bekleniyor.",
                            timeIso = timeIso,
                            variable = WeatherVariable.PRECIPITATION,
                            valueDisplay = "Yağış: ${String.format("%.1f", maxPrecip)} mm/sa",
                        ),
                    )
                }
            }
        }

        return alerts
    }
}
