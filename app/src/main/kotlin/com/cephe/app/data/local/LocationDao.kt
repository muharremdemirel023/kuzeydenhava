package com.cephe.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationDao {

    @Query("SELECT * FROM saved_locations ORDER BY sortOrder ASC, id ASC")
    fun observeLocations(): Flow<List<SavedLocationEntity>>

    @Query("SELECT * FROM saved_locations WHERE isSelected = 1 LIMIT 1")
    fun observeSelectedLocation(): Flow<SavedLocationEntity?>

    @Query("SELECT * FROM saved_locations ORDER BY sortOrder ASC, id ASC")
    suspend fun getAllLocations(): List<SavedLocationEntity>

    @Query("SELECT COUNT(*) FROM saved_locations")
    suspend fun getCount(): Int

    @Query("SELECT MAX(sortOrder) FROM saved_locations")
    suspend fun getMaxSortOrder(): Int?

    @Query(
        """
        SELECT * FROM saved_locations
        WHERE (:remoteId IS NOT NULL AND remoteId = :remoteId)
           OR (ABS(latitude - :latitude) < 0.01 AND ABS(longitude - :longitude) < 0.01)
        LIMIT 1
        """,
    )
    suspend fun findMatching(remoteId: Long?, latitude: Double, longitude: Double): SavedLocationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: SavedLocationEntity): Long

    @Update
    suspend fun updateAll(entities: List<SavedLocationEntity>)

    @Query("UPDATE saved_locations SET isSelected = 0")
    suspend fun clearSelection()

    @Query("UPDATE saved_locations SET isSelected = 1 WHERE id = :locationId")
    suspend fun markSelected(locationId: Long)

    @Query("DELETE FROM saved_locations WHERE id = :locationId")
    suspend fun deleteById(locationId: Long)

    @Transaction
    suspend fun selectLocation(locationId: Long) {
        clearSelection()
        markSelected(locationId)
    }

    @Transaction
    suspend fun insertAndSelect(entity: SavedLocationEntity): Long {
        clearSelection()
        return insert(entity.copy(isSelected = true))
    }
}
