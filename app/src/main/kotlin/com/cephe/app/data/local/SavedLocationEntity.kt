package com.cephe.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.cephe.app.domain.model.WeatherLocation

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val remoteId: Long? = null,
    val name: String,
    val region: String = "",
    val country: String = "",
    val latitude: Double,
    val longitude: Double,
    val sortOrder: Int,
    val isSelected: Boolean,
) {
    fun toDomain(): WeatherLocation = WeatherLocation(
        id = id,
        remoteId = remoteId,
        name = name,
        region = region,
        country = country,
        latitude = latitude,
        longitude = longitude,
    )
}
