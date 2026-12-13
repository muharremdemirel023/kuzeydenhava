package com.cephe.app.ui.alerts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.KuzeydenRepository
import com.cephe.app.domain.model.ActiveAlert
import com.cephe.app.domain.model.AlertRule
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

sealed interface KuzeydenAlertsUiState {
    data object Loading : KuzeydenAlertsUiState
    data class Success(
        val selectedTab: String,
        val activeAlerts: List<ActiveAlert>,
        val rules: List<AlertRule>,
        val isPermissionGranted: Boolean = false, // Bildirim izni durumu
    ) : KuzeydenAlertsUiState
}

@HiltViewModel
class AlertsViewModel @Inject constructor(
    private val repository: KuzeydenRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<KuzeydenAlertsUiState>(KuzeydenAlertsUiState.Loading)
    val uiState: StateFlow<KuzeydenAlertsUiState> = _uiState.asStateFlow()

    init {
        repository.getSelectedPlace()
            .onEach { place ->
                combine(
                    repository.getActiveAlerts(place.id),
                    repository.getAlertRules(place.id),
                ) { alerts, rules ->
                    _uiState.value = KuzeydenAlertsUiState.Success(
                        selectedTab = "Aktif",
                        activeAlerts = alerts,
                        rules = rules,
                        isPermissionGranted = false, // Varsayılan olarak izin Uyarısı göstermek için false
                    )
                }.launchIn(viewModelScope)
            }
            .launchIn(viewModelScope)
    }

    fun selectTab(tab: String) {
        val current = _uiState.value
        if (current is KuzeydenAlertsUiState.Success) {
            _uiState.value = current.copy(selectedTab = tab)
        }
    }

    fun toggleRule(ruleId: String, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.toggleAlertRule(ruleId, isEnabled)
        }
    }
}
