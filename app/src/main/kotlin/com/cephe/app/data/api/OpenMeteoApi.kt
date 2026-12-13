package com.cephe.app.data.api

import com.cephe.app.data.dto.ForecastResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApi {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("hourly") hourly: String = HOURLY_VARIABLES,
        @Query("models") models: String,
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = DEFAULT_FORECAST_DAYS,
    ): ForecastResponseDto

    companion object {
        const val BASE_URL = "https://api.open-meteo.com/"
        const val DEFAULT_FORECAST_DAYS = 10
        const val HOURLY_VARIABLES =
            "temperature_2m,precipitation,snowfall,wind_speed_10m,wind_gusts_10m,pressure_msl"
    }
}
