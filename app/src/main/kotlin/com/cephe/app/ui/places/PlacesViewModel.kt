package com.cephe.app.ui.places

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.Place
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface KuzeydenPlacesUiState {
    data object Loading : KuzeydenPlacesUiState
    data class Success(
        val places: List<Place>,
        val searchQuery: String = "",
    ) : KuzeydenPlacesUiState
}

@HiltViewModel
class PlacesViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<KuzeydenPlacesUiState>(KuzeydenPlacesUiState.Loading)
    val uiState: StateFlow<KuzeydenPlacesUiState> = _uiState.asStateFlow()

    init {
        repository.getSavedPlaces()
            .onEach { list ->
                _uiState.value = KuzeydenPlacesUiState.Success(places = list)
            }
            .launchIn(viewModelScope)
    }

    fun selectPlace(placeId: String) {
        viewModelScope.launch {
            repository.selectPlace(placeId)
        }
    }

    fun addPlace(name: String, district: String, city: String) {
        viewModelScope.launch {
            repository.addPlace(name, district, city)
        }
    }

    fun deletePlace(placeId: String) {
        viewModelScope.launch {
            repository.deletePlace(placeId)
        }
    }

    fun updateSearchQuery(query: String) {
        val current = _uiState.value
        if (current is KuzeydenPlacesUiState.Success) {
            _uiState.value = current.copy(searchQuery = query)
        }
    }
}
