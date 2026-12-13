package com.cephe.app.ui.today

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

sealed interface TodayUiState {
    data object Loading : TodayUiState
    data class Success(val data: TodayWeather) : TodayUiState
    data class Error(val message: String) : TodayUiState
}

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TodayUiState>(TodayUiState.Loading)
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    init {
        repository.getSelectedPlace()
            .onEach { place ->
                repository.getTodayWeather(place.id)
                    .onEach { weather ->
                        _uiState.value = TodayUiState.Success(weather)
                    }
                    .launchIn(viewModelScope)
            }
            .launchIn(viewModelScope)
    }

    fun selectTime(timeKey: String) {
        val current = _uiState.value
        if (current is TodayUiState.Success) {
            val updatedStrip = current.data.hourlyStrip.map { item ->
                item.copy(isSelected = item.timeKey == timeKey)
            }
            val selectedItem = updatedStrip.firstOrNull { it.timeKey == timeKey }
            val updatedData = current.data.copy(
                hourlyStrip = updatedStrip,
                selectedTimeKey = timeKey,
                currentTemp = selectedItem?.temp ?: current.data.currentTemp,
            )
            _uiState.value = TodayUiState.Success(updatedData)
        }
    }
}
