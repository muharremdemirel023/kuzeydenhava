package com.cephe.app.ui.places

import com.cephe.app.data.repository.SavedLocationItem
import com.cephe.app.domain.model.WeatherLocation

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Results(val items: List<WeatherLocation>) : SearchState
    data object Error : SearchState
}

data class PlacesUiState(
    val query: String = "",
    val searchState: SearchState = SearchState.Idle,
    val savedLocations: List<SavedLocationItem> = emptyList(),
)
