package com.cephe.app.data.repository

import com.cephe.app.data.api.GeocodingApi
import com.cephe.app.data.local.LocationDao
import com.cephe.app.data.local.SavedLocationEntity
import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.WeatherLocation
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SavedLocationItem(
    val location: WeatherLocation,
    val isSelected: Boolean,
)

interface LocationRepository {
    fun observeSavedLocations(): Flow<List<SavedLocationItem>>
    fun observeSelectedLocation(): Flow<WeatherLocation>
    suspend fun searchLocations(query: String): Result<List<WeatherLocation>>
    suspend fun selectLocation(locationId: Long)
    suspend fun saveAndSelectLocation(location: WeatherLocation)
    suspend fun moveLocation(locationId: Long, delta: Int)
    suspend fun deleteLocation(locationId: Long)
}

@Singleton
class RoomLocationRepository @Inject constructor(
    private val locationDao: LocationDao,
    private val geocodingApi: GeocodingApi,
) : LocationRepository {

    private val seedMutex = Mutex()

    override fun observeSavedLocations(): Flow<List<SavedLocationItem>> =
        locationDao.observeLocations()
            .onStart { ensureDefaultLocationSeeded() }
            .map { entities ->
                entities.map { entity ->
                    SavedLocationItem(
                        location = entity.toDomain(),
                        isSelected = entity.isSelected,
                    )
                }
            }

    override fun observeSelectedLocation(): Flow<WeatherLocation> =
        locationDao.observeSelectedLocation()
            .onStart { ensureDefaultLocationSeeded() }
            .map { entity ->
                entity?.toDomain() ?: DefaultLocations.ISTANBUL
            }

    override suspend fun searchLocations(query: String): Result<List<WeatherLocation>> {
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            return Result.success(emptyList())
        }
        return try {
            val response = geocodingApi.searchLocations(name = trimmed)
            val mapped = response.results.map { dto ->
                WeatherLocation(
                    id = 0L,
                    remoteId = dto.id,
                    name = dto.name,
                    region = dto.admin1,
                    country = dto.country,
                    latitude = dto.latitude,
                    longitude = dto.longitude,
                )
            }
            Result.success(mapped)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun selectLocation(locationId: Long) {
        ensureDefaultLocationSeeded()
        locationDao.selectLocation(locationId)
    }

    override suspend fun saveAndSelectLocation(location: WeatherLocation) {
        ensureDefaultLocationSeeded()
        val existing = locationDao.findMatching(
            remoteId = location.remoteId,
            latitude = location.latitude,
            longitude = location.longitude,
        )
        if (existing != null) {
            locationDao.selectLocation(existing.id)
            return
        }

        val nextSortOrder = (locationDao.getMaxSortOrder() ?: -1) + 1
        locationDao.insertAndSelect(
            SavedLocationEntity(
                remoteId = location.remoteId,
                name = location.name,
                region = location.region,
                country = location.country,
                latitude = location.latitude,
                longitude = location.longitude,
                sortOrder = nextSortOrder,
                isSelected = true,
            ),
        )
    }

    override suspend fun moveLocation(locationId: Long, delta: Int) {
        ensureDefaultLocationSeeded()
        val list = locationDao.getAllLocations().toMutableList()
        val currentIndex = list.indexOfFirst { it.id == locationId }
        if (currentIndex == -1) return

        val targetIndex = (currentIndex + delta).coerceIn(0, list.lastIndex)
        if (targetIndex == currentIndex) return

        val item = list.removeAt(currentIndex)
        list.add(targetIndex, item)
        val reindexed = list.mapIndexed { index, entity ->
            entity.copy(sortOrder = index)
        }
        locationDao.updateAll(reindexed)
    }

    override suspend fun deleteLocation(locationId: Long) {
        ensureDefaultLocationSeeded()
        val list = locationDao.getAllLocations()
        if (list.size <= 1) return

        val deletingSelected = list.firstOrNull { it.id == locationId }?.isSelected == true
        locationDao.deleteById(locationId)

        if (deletingSelected) {
            val remaining = locationDao.getAllLocations()
            remaining.firstOrNull()?.let { first ->
                locationDao.selectLocation(first.id)
            }
        }
    }

    private suspend fun ensureDefaultLocationSeeded() {
        seedMutex.withLock {
            if (locationDao.getCount() == 0) {
                val istanbul = DefaultLocations.ISTANBUL
                locationDao.insert(
                    SavedLocationEntity(
                        remoteId = istanbul.remoteId,
                        name = istanbul.name,
                        region = istanbul.region,
                        country = istanbul.country,
                        latitude = istanbul.latitude,
                        longitude = istanbul.longitude,
                        sortOrder = 0,
                        isSelected = true,
                    ),
                )
            }
        }
    }
}
