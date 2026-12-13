package com.cephe.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cephe.app.data.repository.LocationRepository
import com.cephe.app.data.repository.UserPreferencesRepository
import com.cephe.app.domain.ConsensusCalculator
import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.UserPreferences
import com.cephe.app.domain.model.WeatherLocation
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import com.cephe.app.domain.usecase.GetForecastUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ConsensusViewModel @Inject constructor(
    private val getForecastUseCase: GetForecastUseCase,
    private val locationRepository: LocationRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val consensusCalculator: ConsensusCalculator,
) : ViewModel() {

    private val _uiState = MutableStateFlow<ConsensusUiState>(ConsensusUiState.Loading)
    val uiState: StateFlow<ConsensusUiState> = _uiState.asStateFlow()

    private var currentVariable: WeatherVariable = WeatherVariable.TEMPERATURE
    private var currentLocation: WeatherLocation = DefaultLocations.ISTANBUL
    private var currentPreferences: UserPreferences = UserPreferences()
    private var fetchJob: Job? = null

    init {
        viewModelScope.launch {
            combine(
                locationRepository.observeSelectedLocation().distinctUntilChanged(),
                preferencesRepository.observeUserPreferences().distinctUntilChanged(),
            ) { location, preferences ->
                location to preferences
            }.collect { (location, preferences) ->
                val locationChanged = currentLocation != location
                currentLocation = location
                currentPreferences = preferences

                triggerFetch(
                    location = location,
                    userPreferences = preferences,
                    forceRefresh = locationChanged,
                )
            }
        }
    }

    fun loadForecast(forceRefresh: Boolean = true) {
        triggerFetch(
            location = currentLocation,
            userPreferences = currentPreferences,
            forceRefresh = forceRefresh,
        )
    }

    private fun triggerFetch(
        location: WeatherLocation,
        userPreferences: UserPreferences,
        forceRefresh: Boolean,
    ) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.value = ConsensusUiState.Loading
            val requestedModels = WeatherModel.ALL_MODELS
            val result = getForecastUseCase(
                location = location,
                models = requestedModels,
                forceRefresh = forceRefresh,
            )

            result.fold(
                onSuccess = { bundle ->
                    val activeModelsList = WeatherModel.ALL_MODELS.filter {
                        userPreferences.activeModels.contains(it)
                    }.ifEmpty { WeatherModel.ALL_MODELS }

                    _uiState.value = buildSuccessState(
                        locationName = location.name,
                        bundle = bundle,
                        models = activeModelsList,
                        variable = currentVariable,
                        selectedHourIndex = null,
                    )
                },
                onFailure = { throwable ->
                    _uiState.value = ConsensusUiState.Error(
                        isNetworkError = throwable is IOException,
                    )
                },
            )
        }
    }

    fun onVariableSelected(variable: WeatherVariable) {
        currentVariable = variable
        _uiState.update { current ->
            if (current is ConsensusUiState.Success) {
                buildSuccessState(
                    locationName = current.locationName,
                    bundle = current.forecast,
                    models = current.activeModels,
                    variable = variable,
                    selectedHourIndex = current.selectedHourIndex,
                )
            } else {
                current
            }
        }
    }

    fun onHourSelected(index: Int?) {
        _uiState.update { current ->
            if (current is ConsensusUiState.Success) {
                current.copy(selectedHourIndex = index)
            } else {
                current
            }
        }
    }

    private fun buildSuccessState(
        locationName: String,
        bundle: ForecastBundle,
        models: List<WeatherModel>,
        variable: WeatherVariable,
        selectedHourIndex: Int?,
    ): ConsensusUiState.Success {
        val allValues = models.flatMap { model ->
            bundle.seriesByModel[model]?.valuesFor(variable).orEmpty()
        }.filterNotNull()

        val minVal = allValues.minOrNull() ?: 0.0
        val maxVal = allValues.maxOrNull() ?: 0.0
        val consensus = consensusCalculator.calculate(
            bundle = bundle,
            variable = variable,
            activeModels = models,
        )

        return ConsensusUiState.Success(
            locationName = locationName,
            forecast = bundle,
            activeModels = models,
            selectedVariable = variable,
            consensusResult = consensus,
            minValue = minVal,
            maxValue = maxVal,
            selectedHourIndex = selectedHourIndex,
        )
    }
}
