package com.cephe.app.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.ExploreData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

sealed interface ExploreUiState {
    data object Loading : ExploreUiState
    data class Success(
        val selectedTab: String,
        val selectedFilter: String,
        val data: ExploreData,
    ) : ExploreUiState
}

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ExploreUiState>(ExploreUiState.Loading)
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        repository.getExploreData("Yağış")
            .onEach { exploreData ->
                _uiState.value = ExploreUiState.Success(
                    selectedTab = "Sıralama",
                    selectedFilter = "Yağış",
                    data = exploreData,
                )
            }
            .launchIn(viewModelScope)
    }

    fun selectTab(tab: String) {
        val current = _uiState.value
        if (current is ExploreUiState.Success) {
            _uiState.value = current.copy(selectedTab = tab)
        }
    }

    fun selectFilter(filter: String) {
        val current = _uiState.value
        if (current is ExploreUiState.Success) {
            _uiState.value = current.copy(selectedFilter = filter)
        }
    }
}
