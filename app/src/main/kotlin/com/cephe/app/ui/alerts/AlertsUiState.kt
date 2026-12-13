package com.cephe.app.ui.alerts

import com.cephe.app.domain.model.AlertCategory
import com.cephe.app.domain.model.WeatherAlert

sealed interface AlertsUiState {
    data object Loading : AlertsUiState
    data class Error(val isNetworkError: Boolean) : AlertsUiState
    data class Success(
        val locationName: String,
        val selectedCategory: AlertCategory,
        val allAlerts: List<WeatherAlert>,
        val filteredAlerts: List<WeatherAlert>,
        val highSeverityCount: Int,
        val mediumSeverityCount: Int,
    ) : AlertsUiState
}
