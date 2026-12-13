package com.cephe.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.AppSettingsData
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface KuzeydenSettingsUiState {
    data object Loading : KuzeydenSettingsUiState
    data class Success(val settings: AppSettingsData) : KuzeydenSettingsUiState
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<KuzeydenSettingsUiState>(KuzeydenSettingsUiState.Loading)
    val uiState: StateFlow<KuzeydenSettingsUiState> = _uiState.asStateFlow()

    init {
        repository.getAppSettings()
            .onEach { settings ->
                _uiState.value = KuzeydenSettingsUiState.Success(settings)
            }
            .launchIn(viewModelScope)
    }

    fun toggleReduceMotion(enabled: Boolean) {
        val current = _uiState.value
        if (current is KuzeydenSettingsUiState.Success) {
            val updated = current.settings.copy(reduceMotion = enabled)
            viewModelScope.launch {
                repository.updateAppSettings(updated)
            }
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        val current = _uiState.value
        if (current is KuzeydenSettingsUiState.Success) {
            val updated = current.settings.copy(notificationsEnabled = enabled)
            viewModelScope.launch {
                repository.updateAppSettings(updated)
            }
        }
    }
}
