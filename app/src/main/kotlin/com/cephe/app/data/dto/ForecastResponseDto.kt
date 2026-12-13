package com.cephe.app.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class ForecastResponseDto(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = "",
    @SerialName("utc_offset_seconds")
    val utcOffsetSeconds: Int = 0,
    val hourly: JsonObject = JsonObject(emptyMap()),
)
