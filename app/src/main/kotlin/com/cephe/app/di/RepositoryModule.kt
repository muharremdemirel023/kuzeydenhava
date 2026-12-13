package com.cephe.app.di

import com.cephe.app.data.fake.FakeKuzeydenRepository
import com.cephe.app.data.repository.DataStoreUserPreferencesRepository
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.data.repository.LocationRepository
import com.cephe.app.data.repository.OpenMeteoWeatherRepository
import com.cephe.app.data.repository.RoomLocationRepository
import com.cephe.app.data.repository.UserPreferencesRepository
import com.cephe.app.data.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindKuzeydenRepository(
        impl: FakeKuzeydenRepository,
    ): KuzeydenRepository

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(
        impl: OpenMeteoWeatherRepository,
    ): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindLocationRepository(
        impl: RoomLocationRepository,
    ): LocationRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(
        impl: DataStoreUserPreferencesRepository,
    ): UserPreferencesRepository
}
