package com.cephe.app.ui.compare

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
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
import com.cephe.app.domain.model.DefaultLocations
import com.cephe.app.domain.model.ForecastBundle
import com.cephe.app.domain.model.ModelHourlySeries
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import com.cephe.app.ui.components.FrontDivider
import com.cephe.app.ui.components.FrontStyle
import com.cephe.app.ui.components.lineColor
import com.cephe.app.ui.theme.CepheTheme

@Composable
fun CompareScreen(
    modifier: Modifier = Modifier,
    viewModel: CompareViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CompareContent(
        uiState = uiState,
        onRetry = { viewModel.loadForecast(forceRefresh = true) },
        onSelectVariable = viewModel::onVariableSelected,
        onSelectTimeStep = viewModel::onTimeStepSelected,
        onCellClick = viewModel::onCellSelected,
        modifier = modifier,
    )
}

@Composable
internal fun CompareContent(
    uiState: CompareUiState,
    onRetry: () -> Unit,
    onSelectVariable: (WeatherVariable) -> Unit,
    onSelectTimeStep: (CompareTimeStep) -> Unit,
    onCellClick: (WeatherModel, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (uiState) {
        CompareUiState.Loading -> {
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

        is CompareUiState.Error -> {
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
                FrontDivider(style = FrontStyle.OCCLUDED)
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(text = stringResource(R.string.action_retry))
                }
            }
        }

        is CompareUiState.Success -> {
            val times = uiState.forecast.hourlyTimesIso
            val variable = uiState.selectedVariable
            val seriesMap = uiState.activeModels.associateWith { model ->
                uiState.forecast.seriesByModel[model]?.valuesFor(variable).orEmpty()
            }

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
                            text = stringResource(R.string.compare_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.compare_subtitle, uiState.locationName),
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

                Spacer(modifier = Modifier.height(14.dp))
                FrontDivider(style = FrontStyle.OCCLUDED)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WeatherVariable.ALL_VARIABLES.forEach { item ->
                        FilterChip(
                            selected = item == variable,
                            onClick = { onSelectVariable(item) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = {
                                Text(
                                    text = stringResource(item.labelResId),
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

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CompareTimeStep.entries.forEach { step ->
                        val labelRes = if (step == CompareTimeStep.THREE_HOURLY) {
                            R.string.compare_step_3h
                        } else {
                            R.string.compare_step_1h
                        }
                        FilterChip(
                            selected = step == uiState.timeStep,
                            onClick = { onSelectTimeStep(step) },
                            modifier = Modifier.heightIn(min = 48.dp),
                            label = {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (times.isEmpty()) {
                    Text(
                        text = stringResource(R.string.home_empty_data),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    CompareHeatmapTable(
                        models = uiState.activeModels,
                        timesIso = times,
                        visibleHourIndices = uiState.visibleHourIndices,
                        seriesByModel = seriesMap,
                        variable = variable,
                        minValue = uiState.minValue,
                        maxValue = uiState.maxValue,
                        selectedCell = uiState.selectedCell,
                        onCellClick = onCellClick,
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    FrontDivider(style = FrontStyle.COLD)
                    Spacer(modifier = Modifier.height(14.dp))

                    RawCellDetailSection(
                        selectedCell = uiState.selectedCell,
                        timesIso = times,
                        models = uiState.activeModels,
                        seriesByModel = seriesMap,
                        variable = variable,
                    )
                }
            }
        }
    }
}

@Composable
private fun RawCellDetailSection(
    selectedCell: SelectedCompareCell?,
    timesIso: List<String>,
    models: List<WeatherModel>,
    seriesByModel: Map<WeatherModel, List<Double?>>,
    variable: WeatherVariable,
) {
    if (selectedCell == null) {
        Text(
            text = stringResource(R.string.compare_tap_cell_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        return
    }

    val unitLabel = stringResource(variable.unitResId)
    val iso = timesIso.getOrNull(selectedCell.hourIndex).orEmpty()
    val formattedTimestamp = formatFullTimestamp(iso)
    val selectedValue = seriesByModel[selectedCell.model]?.getOrNull(selectedCell.hourIndex)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(R.string.compare_raw_detail_title),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .background(selectedCell.model.lineColor()),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${stringResource(selectedCell.model.labelResId)} · $formattedTimestamp",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = if (selectedValue != null) {
                "${formatRawCellValue(variable, selectedValue)} $unitLabel"
            } else {
                stringResource(R.string.compare_raw_value_missing)
            },
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Aynı saatteki tüm modellerin ham değerleri
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            models.forEach { model ->
                val raw = seriesByModel[model]?.getOrNull(selectedCell.hourIndex)
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(3.dp)
                                .background(model.lineColor()),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(model.labelResId),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(
                        text = if (raw != null) {
                            "${formatRawCellValue(variable, raw)} $unitLabel"
                        } else {
                            stringResource(R.string.value_missing)
                        },
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

private fun formatFullTimestamp(isoDateTime: String): String {
    val parts = isoDateTime.split('T')
    if (parts.size != 2) return isoDateTime
    val dateParts = parts[0].split('-')
    val formattedDate = if (dateParts.size == 3) {
        "${dateParts[2]}.${dateParts[1]}.${dateParts[0]}"
    } else {
        parts[0]
    }
    return "$formattedDate · ${parts[1]}"
}

@Preview(showBackground = true)
@Composable
private fun CompareScreenPreview() {
    val times = List(24) { h -> "2026-12-12T${h.toString().padStart(2, '0')}:00" }
    val bundle = ForecastBundle(
        location = DefaultLocations.ISTANBUL,
        timezone = "Europe/Istanbul",
        hourlyTimesIso = times,
        seriesByModel = mapOf(
            WeatherModel.ECMWF_IFS to ModelHourlySeries(
                model = WeatherModel.ECMWF_IFS,
                temperaturesC = List(24) { 6.0 + it * 0.25 },
                precipitationMm = List(24) { 0.0 },
                snowfallCm = List(24) { 0.0 },
                windSpeedKmh = List(24) { 15.0 },
                windGustsKmh = List(24) { 30.0 },
                pressureHpa = List(24) { 1012.0 },
            ),
            WeatherModel.ECMWF_AIFS to ModelHourlySeries(
                model = WeatherModel.ECMWF_AIFS,
                temperaturesC = List(24) { 5.5 + it * 0.22 },
                precipitationMm = List(24) { 0.0 },
                snowfallCm = List(24) { 0.0 },
                windSpeedKmh = List(24) { 14.0 },
                windGustsKmh = List(24) { null },
                pressureHpa = List(24) { 1012.0 },
            ),
            WeatherModel.GFS to ModelHourlySeries(
                model = WeatherModel.GFS,
                temperaturesC = List(24) { 4.8 + it * 0.3 },
                precipitationMm = List(24) { 0.0 },
                snowfallCm = List(24) { 0.0 },
                windSpeedKmh = List(24) { 19.0 },
                windGustsKmh = List(24) { 35.0 },
                pressureHpa = List(24) { 1011.0 },
            ),
            WeatherModel.ICON to ModelHourlySeries(
                model = WeatherModel.ICON,
                temperaturesC = List(24) { 6.4 + it * 0.2 },
                precipitationMm = List(24) { 0.0 },
                snowfallCm = List(24) { 0.0 },
                windSpeedKmh = List(24) { 17.0 },
                windGustsKmh = List(24) { 32.0 },
                pressureHpa = List(24) { 1013.0 },
            ),
        ),
        fetchedAtEpochMillis = 0L,
    )
    CepheTheme {
        CompareContent(
            uiState = CompareUiState.Success(
                locationName = DefaultLocations.ISTANBUL.name,
                forecast = bundle,
                activeModels = WeatherModel.ALL_MODELS,
                selectedVariable = WeatherVariable.TEMPERATURE,
                timeStep = CompareTimeStep.THREE_HOURLY,
                visibleHourIndices = (0 until 24 step 3).toList(),
                minValue = 4.8,
                maxValue = 11.7,
                selectedCell = SelectedCompareCell(WeatherModel.ECMWF_IFS, 9),
            ),
            onRetry = {},
            onSelectVariable = {},
            onSelectTimeStep = {},
            onCellClick = { _, _ -> },
        )
    }
}
