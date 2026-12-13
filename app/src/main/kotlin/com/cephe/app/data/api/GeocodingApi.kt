package com.cephe.app.data.api

import com.cephe.app.data.dto.GeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApi {

    @GET("v1/search")
    suspend fun searchLocations(
        @Query("name") name: String,
        @Query("count") count: Int = DEFAULT_RESULT_COUNT,
        @Query("language") language: String = DEFAULT_LANGUAGE,
    ): GeocodingResponseDto

    companion object {
        const val BASE_URL = "https://geocoding-api.open-meteo.com/"
        const val DEFAULT_RESULT_COUNT = 10
        const val DEFAULT_LANGUAGE = "tr"
    }
}
