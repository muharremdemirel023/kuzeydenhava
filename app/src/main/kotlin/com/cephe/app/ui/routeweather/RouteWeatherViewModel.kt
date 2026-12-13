package com.cephe.app.ui.routeweather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.RouteForecastData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface RouteWeatherUiState {
    data object Loading : RouteWeatherUiState
    data class Success(val forecast: RouteForecastData) : RouteWeatherUiState
}

@HiltViewModel
class RouteWeatherViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RouteWeatherUiState>(RouteWeatherUiState.Loading)
    val uiState: StateFlow<RouteWeatherUiState> = _uiState.asStateFlow()

    init {
        repository.getRouteForecast("Samandıra", "Dudullu OSB", "Otomobil")
            .onEach { forecast ->
                _uiState.value = RouteWeatherUiState.Success(forecast)
            }
            .launchIn(viewModelScope)
    }

    fun updateTransportMode(mode: String) {
        val current = _uiState.value
        if (current is RouteWeatherUiState.Success) {
            _uiState.value = RouteWeatherUiState.Success(current.forecast.copy(transportMode = mode))
        }
    }
}
