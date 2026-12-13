package com.cephe.app.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cephe.app.R
import com.cephe.app.domain.ConsensusCalculator
import com.cephe.app.domain.ConsensusLevel
import com.cephe.app.domain.ConsensusResult
import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.ModelHourlySeries
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import com.cephe.app.ui.components.FrontDivider
import com.cephe.app.ui.components.FrontStyle
import com.cephe.app.ui.components.ModelLegendRow
import com.cephe.app.ui.components.VariableLineChart
import com.cephe.app.ui.theme.CepheTheme
import com.cephe.app.ui.theme.ConsensusColors

@Composable
fun ConsensusScreen(
    modifier: Modifier = Modifier,
    viewModel: ConsensusViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ConsensusContent(
        uiState = uiState,
        onRetry = viewModel::loadForecast,
        onSelectVariable = viewModel::onVariableSelected,
        onSelectHour = viewModel::onHourSelected,
        modifier = modifier,
    )
}

@Composable
internal fun ConsensusContent(
    uiState: ConsensusUiState,
    onRetry: () -> Unit,
    onSelectVariable: (WeatherVariable) -> Unit,
    onSelectHour: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        ConsensusUiState.Loading -> {
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = stringResource(R.string.home_loading),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        is ConsensusUiState.Error -> {
            val errorBodyRes = if (uiState.isNetworkError) {
                R.string.home_error_network
            } else {
                R.string.home_error_unknown
            }
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 28.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.home_error_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(errorBodyRes),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                FrontDivider(style = FrontStyle.COLD)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }

        is ConsensusUiState.Success -> {
            val times = uiState.forecast.hourlyTimesIso
            val variable = uiState.selectedVariable
            val unitLabel = stringResource(variable.unitResId)
            val variableLabel = stringResource(variable.labelResId)
            val seriesMap = uiState.activeModels.associateWith { model ->
                uiState.forecast.seriesByModel[model]?.valuesFor(variable).orEmpty()
            }
            val selectedValues = if (uiState.selectedHourIndex != null) {
                uiState.activeModels.associateWith { model ->
                    seriesMap[model]?.getOrNull(uiState.selectedHourIndex)
                }
            } else {
                emptyMap()
            }
            val modelNamesText = uiState.activeModels
                .map { stringResource(it.labelResId) }
                .joinToString(separator = ", ")

            val consensusSummaryLabel = when (val consensus = uiState.consensusResult) {
                ConsensusResult.Unavailable -> stringResource(R.string.consensus_unavailable)
                is ConsensusResult.Calculated -> when (consensus.level) {
                    ConsensusLevel.HIGH -> stringResource(R.string.consensus_level_high)
                    ConsensusLevel.MEDIUM -> stringResource(R.string.consensus_level_medium)
                    ConsensusLevel.LOW -> stringResource(R.string.consensus_level_low)
                }
            }

            val chartDescription = stringResource(
                R.string.home_chart_summary,
                uiState.locationName,
                10,
                variableLabel.lowercase(),
                uiState.minValue,
                unitLabel,
                uiState.maxValue,
                consensusSummaryLabel.lowercase(),
                modelNamesText,
            )

            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.locationName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(
                                R.string.home_forecast_subtitle,
                                uiState.activeModels.size,
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(text = stringResource(R.string.action_refresh))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                ConsensusScoreHeader(
                    consensusResult = uiState.consensusResult,
                    unitLabel = unitLabel,
                )

                Spacer(modifier = Modifier.height(16.dp))
                FrontDivider(style = FrontStyle.COLD)
                Spacer(modifier = Modifier.height(14.dp))

                VariableSelectorRow(
                    selectedVariable = variable,
                    onSelectVariable = onSelectVariable,
                )

                Spacer(modifier = Modifier.height(14.dp))

                if (times.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_empty_data),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    val selectedTimeLabel = uiState.selectedHourIndex
                        ?.let { times.getOrNull(it) }
                        ?.let(::formatDisplayTimestamp)

                    if (selectedTimeLabel != null) {
                        Text(
                            text = "${stringResource(R.string.home_selected_hour_prefix)} $selectedTimeLabel",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    ModelLegendRow(
                        models = uiState.activeModels,
                        valuesByModel = selectedValues,
                        unitLabel = if (variable == WeatherVariable.TEMPERATURE) unitLabel else " $unitLabel",
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    val hourlyPoints = (uiState.consensusResult as? ConsensusResult.Calculated)
                        ?.hourlyPoints
                        .orEmpty()

                    VariableLineChart(
                        variable = variable,
                        timesIso = times,
                        seriesByModel = seriesMap,
                        models = uiState.activeModels,
                        hourlyConsensus = hourlyPoints,
                        selectedHourIndex = uiState.selectedHourIndex,
                        onSelectHour = onSelectHour,
                        chartContentDescription = chartDescription,
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (selectedTimeLabel == null) {
                        Text(
                            text = stringResource(R.string.home_scrub_hint),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConsensusScoreHeader(
    consensusResult: ConsensusResult,
    unitLabel: String,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.consensus_score_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(4.dp))
        when (consensusResult) {
            ConsensusResult.Unavailable -> {
                Text(
                    text = stringResource(R.string.consensus_unavailable),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.consensus_unavailable_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            is ConsensusResult.Calculated -> {
                val (levelTextRes, levelColor) = when (consensusResult.level) {
                    ConsensusLevel.HIGH -> R.string.consensus_level_high to ConsensusColors.High
                    ConsensusLevel.MEDIUM -> R.string.consensus_level_medium to ConsensusColors.Medium
                    ConsensusLevel.LOW -> R.string.consensus_level_low to ConsensusColors.Low
                }
                Text(
                    text = stringResource(
                        R.string.consensus_score_format,
                        stringResource(levelTextRes),
                        consensusResult.scorePercent,
                    ),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = levelColor,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.consensus_spread_summary,
                        consensusResult.averageStdDev,
                        unitLabel,
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun VariableSelectorRow(
    selectedVariable: WeatherVariable,
    onSelectVariable: (WeatherVariable) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        WeatherVariable.SELECTABLE_HOME_VARIABLES.forEach { variable ->
            val selected = variable == selectedVariable
            FilterChip(
                selected = selected,
                onClick = { onSelectVariable(variable) },
                modifier = Modifier.heightIn(min = 48.dp),
                label = {
                    Text(
                        text = stringResource(variable.labelResId),
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

private fun formatDisplayTimestamp(isoDateTime: String): String {
    val parts = isoDateTime.split('T')
    if (parts.size != 2) return isoDateTime
    val dateParts = parts[0].split('-')
    val formattedDate = if (dateParts.size == 3) {
        "${dateParts[2]}.${dateParts[1]}"
    } else {
        parts[0]
    }
    return "$formattedDate · ${parts[1]}"
}

@Preview(showBackground = true)
@Composable
private fun ConsensusSuccessPreview() {
    val sampleTimes = List(72) { hour ->
        val day = 12 + hour / 24
        val h = (hour % 24).toString().padStart(2, '0')
        "2026-12-$day" + "T$h:00"
    }
    val bundle = ForecastBundle(
        location = DefaultLocations.ISTANBUL,
        timezone = "Europe/Istanbul",
        hourlyTimesIso = sampleTimes,
        seriesByModel = mapOf(
            WeatherModel.ECMWF_IFS to ModelHourlySeries(
                model = WeatherModel.ECMWF_IFS,
                temperaturesC = List(72) { 8.0 + (it % 24) * 0.2 },
                precipitationMm = List(72) { 0.0 },
                snowfallCm = List(72) { 0.0 },
                windSpeedKmh = List(72) { 18.0 },
                windGustsKmh = List(72) { 35.0 },
                pressureHpa = List(72) { 1012.0 },
            ),
            WeatherModel.ECMWF_AIFS to ModelHourlySeries(
                model = WeatherModel.ECMWF_AIFS,
                temperaturesC = List(72) { 8.3 + (it % 24) * 0.19 },
                precipitationMm = List(72) { 0.0 },
                snowfallCm = List(72) { 0.0 },
                windSpeedKmh = List(72) { 16.0 },
                windGustsKmh = List(72) { null },
                pressureHpa = List(72) { 1012.0 },
            ),
            WeatherModel.GFS to ModelHourlySeries(
                model = WeatherModel.GFS,
                temperaturesC = List(72) { 7.1 + (it % 24) * 0.23 },
                precipitationMm = List(72) { 0.0 },
                snowfallCm = List(72) { 0.0 },
                windSpeedKmh = List(72) { 21.0 },
                windGustsKmh = List(72) { 40.0 },
                pressureHpa = List(72) { 1012.0 },
            ),
            WeatherModel.ICON to ModelHourlySeries(
                model = WeatherModel.ICON,
                temperaturesC = List(72) { 8.8 + (it % 24) * 0.18 },
                precipitationMm = List(72) { 0.0 },
                snowfallCm = List(72) { 0.0 },
                windSpeedKmh = List(72) { 19.0 },
                windGustsKmh = List(72) { 36.0 },
                pressureHpa = List(72) { 1012.0 },
            ),
        ),
        fetchedAtEpochMillis = 0L,
    )
    val consensus = ConsensusCalculator().calculate(
        bundle = bundle,
        variable = WeatherVariable.TEMPERATURE,
        activeModels = WeatherModel.ALL_MODELS,
    )
    CepheTheme {
        ConsensusContent(
            uiState = ConsensusUiState.Success(
                locationName = DefaultLocations.ISTANBUL.name,
                forecast = bundle,
                activeModels = WeatherModel.ALL_MODELS,
                selectedVariable = WeatherVariable.TEMPERATURE,
                consensusResult = consensus,
                minValue = 7.1,
                maxValue = 13.0,
                selectedHourIndex = 14,
            ),
            onRetry = {},
            onSelectVariable = {},
            onSelectHour = {},
        )
    }
}
