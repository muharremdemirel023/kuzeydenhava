package com.cephe.app.ui.compare

import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable

data class SelectedCompareCell(
    val model: WeatherModel,
    val hourIndex: Int,
)

enum class CompareTimeStep(val hours: Int) {
    THREE_HOURLY(3),
    HOURLY(1),
}

sealed interface CompareUiState {
    data object Loading : CompareUiState

    data class Success(
        val locationName: String,
        val forecast: ForecastBundle,
        val activeModels: List<WeatherModel>,
        val selectedVariable: WeatherVariable,
        val timeStep: CompareTimeStep,
        val visibleHourIndices: List<Int>,
        val minValue: Double,
        val maxValue: Double,
        val selectedCell: SelectedCompareCell? = null,
    ) : CompareUiState

    data class Error(
        val isNetworkError: Boolean,
    ) : CompareUiState
}
