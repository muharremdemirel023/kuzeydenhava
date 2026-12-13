package com.cephe.app.ui.home

import com.cephe.app.domain.ConsensusResult
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable

sealed interface ConsensusUiState {
    data object Loading : ConsensusUiState

    data class Success(
        val locationName: String,
        val forecast: ForecastBundle,
        val activeModels: List<WeatherModel>,
        val selectedVariable: WeatherVariable,
        val consensusResult: ConsensusResult,
        val minValue: Double,
        val maxValue: Double,
        val selectedHourIndex: Int? = null,
    ) : ConsensusUiState

    data class Error(
        val isNetworkError: Boolean,
    ) : ConsensusUiState
}
