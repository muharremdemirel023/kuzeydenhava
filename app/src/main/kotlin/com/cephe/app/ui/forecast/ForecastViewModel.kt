package com.cephe.app.ui.forecast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.ForecastSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface ForecastUiState {
    data object Loading : ForecastUiState
    data class Success(val summary: ForecastSummary, val selectedTab: String) : ForecastUiState
}

@HiltViewModel
class ForecastViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ForecastUiState>(ForecastUiState.Loading)
    val uiState: StateFlow<ForecastUiState> = _uiState.asStateFlow()

    init {
        repository.getSelectedPlace()
            .onEach { place ->
                repository.getDailyForecast(place.id)
                    .onEach { summary ->
                        _uiState.value = ForecastUiState.Success(summary, "Yağış")
                    }
                    .launchIn(viewModelScope)
            }
            .launchIn(viewModelScope)
    }

    fun selectModeTab(tab: String) {
        val current = _uiState.value
        if (current is ForecastUiState.Success) {
            _uiState.value = current.copy(selectedTab = tab)
        }
    }
}
