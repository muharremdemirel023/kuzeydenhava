package com.cephe.app.ui.radar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.RadarFrameData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface RadarUiState {
    data object Loading : RadarUiState
    data class Success(
        val selectedLayer: String, // Yağış, Yıldırım, Dolu
        val frame: RadarFrameData,
        val isPlaying: Boolean = false,
        val timeSliderVal: Float = 30f, // +30 dk
    ) : RadarUiState
}

@HiltViewModel
class RadarViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<RadarUiState>(RadarUiState.Loading)
    val uiState: StateFlow<RadarUiState> = _uiState.asStateFlow()

    init {
        repository.getRadarFrame("Yağış", 30)
            .onEach { frame ->
                _uiState.value = RadarUiState.Success(
                    selectedLayer = "Yağış",
                    frame = frame,
                )
            }
            .launchIn(viewModelScope)
    }

    fun selectLayer(layer: String) {
        val current = _uiState.value
        if (current is RadarUiState.Success) {
            _uiState.value = current.copy(selectedLayer = layer)
        }
    }

    fun togglePlayback() {
        val current = _uiState.value
        if (current is RadarUiState.Success) {
            _uiState.value = current.copy(isPlaying = !current.isPlaying)
        }
    }

    fun updateSlider(valMinutes: Float) {
        val current = _uiState.value
        if (current is RadarUiState.Success) {
            _uiState.value = current.copy(timeSliderVal = valMinutes)
        }
    }
}
