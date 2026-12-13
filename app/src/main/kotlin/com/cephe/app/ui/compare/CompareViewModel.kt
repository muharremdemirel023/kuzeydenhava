package com.cephe.app.ui.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.ModelComparisonData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface CompareModelsUiState {
    data object Loading : CompareModelsUiState
    data class Success(
        val selectedVariable: String,
        val data: ModelComparisonData,
    ) : CompareModelsUiState
}

@HiltViewModel
class CompareViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<CompareModelsUiState>(CompareModelsUiState.Loading)
    val uiState: StateFlow<CompareModelsUiState> = _uiState.asStateFlow()

    init {
        repository.getSelectedPlace()
            .onEach { place ->
                repository.getModelComparison(place.id)
                    .onEach { comparison ->
                        _uiState.value = CompareModelsUiState.Success("Yağış", comparison)
                    }
                    .launchIn(viewModelScope)
            }
            .launchIn(viewModelScope)
    }

    fun selectVariable(variable: String) {
        val current = _uiState.value
        if (current is CompareModelsUiState.Success) {
            _uiState.value = current.copy(selectedVariable = variable)
        }
    }
}
