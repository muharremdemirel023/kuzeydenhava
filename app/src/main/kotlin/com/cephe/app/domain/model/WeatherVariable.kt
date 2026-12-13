package com.cephe.app.domain.model

import androidx.annotation.StringRes
import com.cephe.app.R

enum class WeatherVariable(
    val apiKey: String,
    @param:StringRes val labelResId: Int,
    @param:StringRes val unitResId: Int,
    val isNonNegative: Boolean,
) {
    TEMPERATURE(
        apiKey = "temperature_2m",
        labelResId = R.string.var_temperature,
        unitResId = R.string.unit_celsius,
        isNonNegative = false,
    ),
    PRECIPITATION(
        apiKey = "precipitation",
        labelResId = R.string.var_precipitation,
        unitResId = R.string.unit_mm,
        isNonNegative = true,
    ),
    SNOWFALL(
        apiKey = "snowfall",
        labelResId = R.string.var_snowfall,
        unitResId = R.string.unit_cm,
        isNonNegative = true,
    ),
    WIND_SPEED(
        apiKey = "wind_speed_10m",
        labelResId = R.string.var_wind_speed,
        unitResId = R.string.unit_kmh,
        isNonNegative = true,
    ),
    WIND_GUSTS(
        apiKey = "wind_gusts_10m",
        labelResId = R.string.var_wind_gusts,
        unitResId = R.string.unit_kmh,
        isNonNegative = true,
    ),
    PRESSURE(
        apiKey = "pressure_msl",
        labelResId = R.string.var_pressure,
        unitResId = R.string.unit_hpa,
        isNonNegative = false,
    );

    companion object {
        val SELECTABLE_HOME_VARIABLES: List<WeatherVariable> = listOf(
            TEMPERATURE,
            PRECIPITATION,
            SNOWFALL,
            WIND_SPEED,
        )

        val ALL_VARIABLES: List<WeatherVariable> = entries.toList()
    }
}
