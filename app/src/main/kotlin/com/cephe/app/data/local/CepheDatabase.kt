package com.cephe.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SavedLocationEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class CepheDatabase : RoomDatabase() {
    abstract fun locationDao(): LocationDao
}
