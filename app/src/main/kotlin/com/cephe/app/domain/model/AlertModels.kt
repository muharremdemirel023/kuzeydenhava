package com.cephe.app.domain.model

enum class AlertCategory {
    ALL,
    EXTREME_WEATHER,
    MODEL_DIVERGENCE,
}

enum class AlertSeverity {
    HIGH,
    MEDIUM,
    INFO,
}

data class WeatherAlert(
    val id: String,
    val titleResId: Int,
    val category: AlertCategory,
    val severity: AlertSeverity,
    val description: String,
    val timeIso: String,
    val variable: WeatherVariable,
    val valueDisplay: String,
)
