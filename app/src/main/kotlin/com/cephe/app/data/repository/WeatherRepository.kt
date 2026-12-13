package com.cephe.app.data.repository

import com.cephe.app.data.api.OpenMeteoApi
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.WeatherLocation
import com.cephe.app.domain.model.WeatherModel
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface WeatherRepository {
    suspend fun getForecast(
        location: WeatherLocation,
        models: List<WeatherModel>,
        forceRefresh: Boolean = false,
    ): Result<ForecastBundle>
}

@Singleton
class OpenMeteoWeatherRepository @Inject constructor(
    private val api: OpenMeteoApi,
    private val mapper: ForecastMapper,
) : WeatherRepository {

    private val mutex = Mutex()
    private var cachedKey: CacheKey? = null
    private var cachedBundle: ForecastBundle? = null

    override suspend fun getForecast(
        location: WeatherLocation,
        models: List<WeatherModel>,
        forceRefresh: Boolean,
    ): Result<ForecastBundle> {
        if (models.isEmpty()) {
            return Result.success(
                ForecastBundle(
                    location = location,
                    timezone = "",
                    hourlyTimesIso = emptyList(),
                    seriesByModel = emptyMap(),
                    fetchedAtEpochMillis = System.currentTimeMillis(),
                ),
            )
        }

        val requestKey = CacheKey(
            latitude = location.latitude,
            longitude = location.longitude,
            modelIds = models.map { it.apiId }.toSet(),
        )

        if (!forceRefresh) {
            mutex.withLock {
                val existing = cachedBundle
                val isFresh = existing != null &&
                    cachedKey == requestKey &&
                    (System.currentTimeMillis() - existing.fetchedAtEpochMillis) < IN_MEMORY_CACHE_TTL_MS
                if (isFresh && existing != null) {
                    return Result.success(existing)
                }
            }
        }

        return try {
            val dto = api.getForecast(
                latitude = location.latitude,
                longitude = location.longitude,
                models = models.joinToString(separator = ",") { it.apiId },
            )
            val bundle = mapper.map(
                dto = dto,
                location = location,
                requestedModels = models,
            )
            mutex.withLock {
                cachedKey = requestKey
                cachedBundle = bundle
            }
            Result.success(bundle)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private data class CacheKey(
        val latitude: Double,
        val longitude: Double,
        val modelIds: Set<String>,
    )

    private companion object {
        const val IN_MEMORY_CACHE_TTL_MS = 30 * 60 * 1000L
    }
}
