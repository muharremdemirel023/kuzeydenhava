package com.cephe.app.ui.allmetrics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.TodayWeather
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface AllMetricsUiState {
    data object Loading : AllMetricsUiState
    data class Success(val placeName: String, val weather: TodayWeather) : AllMetricsUiState
}

@HiltViewModel
class AllMetricsViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AllMetricsUiState>(AllMetricsUiState.Loading)
    val uiState: StateFlow<AllMetricsUiState> = _uiState.asStateFlow()

    init {
        repository.getSelectedPlace()
            .onEach { place ->
                repository.getTodayWeather(place.id)
                    .onEach { weather ->
                        _uiState.value = AllMetricsUiState.Success(place.name, weather)
                    }
                    .launchIn(viewModelScope)
            }
            .launchIn(viewModelScope)
    }
}
