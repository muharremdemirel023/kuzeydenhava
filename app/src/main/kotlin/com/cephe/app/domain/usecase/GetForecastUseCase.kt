package com.cephe.app.domain.usecase

import com.cephe.app.data.repository.WeatherRepository
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.WeatherLocation
import com.cephe.app.domain.model.WeatherModel
import javax.inject.Inject

class GetForecastUseCase @Inject constructor(
    private val repository: WeatherRepository,
) {
    suspend operator fun invoke(
        location: WeatherLocation,
        models: List<WeatherModel> = WeatherModel.ALL_MODELS,
        forceRefresh: Boolean = false,
    ): Result<ForecastBundle> = repository.getForecast(
        location = location,
        models = models,
        forceRefresh = forceRefresh,
    )
}
