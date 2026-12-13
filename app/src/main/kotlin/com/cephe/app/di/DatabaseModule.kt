package com.cephe.app.di

import android.content.Context
import androidx.room.Room
import com.cephe.app.data.local.CepheDatabase
import com.cephe.app.data.local.LocationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCepheDatabase(
        @ApplicationContext context: Context,
    ): CepheDatabase = Room.databaseBuilder(
        context = context,
        klass = CepheDatabase::class.java,
        name = "cephe.db",
    ).build()

    @Provides
    fun provideLocationDao(database: CepheDatabase): LocationDao = database.locationDao()
}
