package com.cephe.app.ui.hourly

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.HourlyForecastRow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface HourlyUiState {
    data object Loading : HourlyUiState
    data class Success(
        val placeName: String,
        val selectedDayTab: String,
        val rows: List<HourlyForecastRow>,
    ) : HourlyUiState
}

@HiltViewModel
class HourlyViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<HourlyUiState>(HourlyUiState.Loading)
    val uiState: StateFlow<HourlyUiState> = _uiState.asStateFlow()

    init {
        repository.getSelectedPlace()
            .onEach { place ->
                repository.getHourlyForecast(place.id, "Bugün")
                    .onEach { rows ->
                        _uiState.value = HourlyUiState.Success(place.name, "Bugün", rows)
                    }
                    .launchIn(viewModelScope)
            }
            .launchIn(viewModelScope)
    }

    fun selectDayTab(dayTab: String) {
        val current = _uiState.value
        if (current is HourlyUiState.Success) {
            _uiState.value = current.copy(selectedDayTab = dayTab)
        }
    }
}
