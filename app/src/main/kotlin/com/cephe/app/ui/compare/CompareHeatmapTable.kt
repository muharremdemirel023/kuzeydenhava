package com.cephe.app.ui.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.cephe.app.R
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import com.cephe.app.ui.components.lineColor
import java.util.Locale
import kotlin.math.roundToInt

private val MODEL_LABEL_WIDTH = 104.dp
private val TIME_COLUMN_WIDTH = 56.dp
private val HEADER_HEIGHT = 44.dp
private val CELL_HEIGHT = 48.dp

@Composable
fun CompareHeatmapTable(
    models: List<WeatherModel>,
    timesIso: List<String>,
    visibleHourIndices: List<Int>,
    seriesByModel: Map<WeatherModel, List<Double?>>,
    variable: WeatherVariable,
    minValue: Double,
    maxValue: Double,
    selectedCell: SelectedCompareCell?,
    onCellClick: (WeatherModel, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val headerBg = MaterialTheme.colorScheme.surfaceContainerLow
    val dividerColor = MaterialTheme.colorScheme.outlineVariant
    val emptyBg = MaterialTheme.colorScheme.surfaceContainerLow
    val unitLabel = stringResource(variable.unitResId)
    val missingText = stringResource(R.string.value_missing)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth()) {
            // Sabit sol sütun: Model satır başlıkları
            Column(modifier = Modifier.width(MODEL_LABEL_WIDTH)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(HEADER_HEIGHT)
                        .background(headerBg)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = stringResource(R.string.compare_model_column_header),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                HorizontalDivider(thickness = 1.dp, color = dividerColor)

                models.forEach { model ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(CELL_HEIGHT)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(end = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(26.dp)
                                .background(model.lineColor()),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(model.labelResId),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    HorizontalDivider(thickness = 1.dp, color = dividerColor)
                }
            }

            // Yatay kaydırılabilir zaman sütunları
            LazyRow(modifier = Modifier.weight(1f)) {
                items(
                    items = visibleHourIndices,
                    key = { it },
                ) { hourIndex ->
                    val isoTime = timesIso.getOrNull(hourIndex).orEmpty()
                    val (dateLabel, hourLabel) = splitDateAndHour(isoTime)
                    val showDate = hourIndex == 0 || hourLabel == "00:00"

                    Column(modifier = Modifier.width(TIME_COLUMN_WIDTH)) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(HEADER_HEIGHT)
                                .background(headerBg)
                                .padding(horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            if (showDate) {
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                            Text(
                                text = hourLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = dividerColor)

                        models.forEach { model ->
                            val value = seriesByModel[model]?.getOrNull(hourIndex)
                            val isSelected = selectedCell?.model == model &&
                                selectedCell.hourIndex == hourIndex
                            val cellBg = if (value == null) {
                                emptyBg
                            } else {
                                cellColorFor(
                                    variable = variable,
                                    value = value,
                                    minValue = minValue,
                                    maxValue = maxValue,
                                )
                            }
                            val textColor = if (value == null) {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            } else if (cellBg.luminance() > 0.45f) {
                                Color(0xFF0A111D)
                            } else {
                                Color(0xFFF0F6FC)
                            }

                            val compactValue = if (value != null) {
                                formatCompactCellValue(variable, value)
                            } else {
                                missingText
                            }
                            val fullValueText = if (value != null) {
                                "${formatRawCellValue(variable, value)} $unitLabel"
                            } else {
                                missingText
                            }
                            val cellDescription = stringResource(
                                R.string.compare_cell_description,
                                stringResource(model.labelResId),
                                "$dateLabel $hourLabel",
                                fullValueText,
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(CELL_HEIGHT)
                                    .background(cellBg)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        } else {
                                            Modifier.border(
                                                width = 0.5.dp,
                                                color = dividerColor.copy(alpha = 0.4f),
                                            )
                                        },
                                    )
                                    .semantics { contentDescription = cellDescription }
                                    .clickable { onCellClick(model, hourIndex) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = compactValue,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                    color = textColor,
                                    maxLines = 1,
                                )
                            }
                            HorizontalDivider(thickness = 1.dp, color = dividerColor)
                        }
                    }
                }
            }
        }
    }
}

private fun cellColorFor(
    variable: WeatherVariable,
    value: Double,
    minValue: Double,
    maxValue: Double,
): Color {
    val span = (maxValue - minValue).takeIf { it > 0.001 } ?: 1.0
    val t = ((value - minValue) / span).toFloat().coerceIn(0f, 1f)

    return when (variable) {
        WeatherVariable.TEMPERATURE -> {
            when {
                t < 0.35f -> lerp(Color(0xFF103766), Color(0xFF186A8C), t / 0.35f)
                t < 0.70f -> lerp(Color(0xFF186A8C), Color(0xFF8C6B1F), (t - 0.35f) / 0.35f)
                else -> lerp(Color(0xFF8C6B1F), Color(0xFFA8422B), (t - 0.70f) / 0.30f)
            }
        }

        WeatherVariable.PRECIPITATION -> {
            if (value <= 0.01) {
                Color(0xFF0F1A2B)
            } else {
                lerp(Color(0xFF134873), Color(0xFF39C4B6), t)
            }
        }

        WeatherVariable.SNOWFALL -> {
            if (value <= 0.01) {
                Color(0xFF0F1A2B)
            } else {
                lerp(Color(0xFF284673), Color(0xFF82CAFF), t)
            }
        }

        WeatherVariable.WIND_SPEED, WeatherVariable.WIND_GUSTS -> {
            when {
                t < 0.5f -> lerp(Color(0xFF11263D), Color(0xFF1A668A), t / 0.5f)
                else -> lerp(Color(0xFF1A668A), Color(0xFFB56E1B), (t - 0.5f) / 0.5f)
            }
        }

        WeatherVariable.PRESSURE -> {
            when {
                t < 0.5f -> lerp(Color(0xFF5D3460), Color(0xFF1A4773), t / 0.5f)
                else -> lerp(Color(0xFF1A4773), Color(0xFF186E68), (t - 0.5f) / 0.5f)
            }
        }
    }
}

private fun formatCompactCellValue(variable: WeatherVariable, value: Double): String = when (variable) {
    WeatherVariable.TEMPERATURE -> "${value.roundToInt()}°"
    WeatherVariable.PRECIPITATION, WeatherVariable.SNOWFALL -> {
        if (value == 0.0) "0" else String.format(Locale.getDefault(), "%.1f", value)
    }
    WeatherVariable.WIND_SPEED, WeatherVariable.WIND_GUSTS, WeatherVariable.PRESSURE ->
        value.roundToInt().toString()
}

fun formatRawCellValue(variable: WeatherVariable, value: Double): String = when (variable) {
    WeatherVariable.TEMPERATURE -> String.format(Locale.getDefault(), "%.1f", value)
    WeatherVariable.PRECIPITATION, WeatherVariable.SNOWFALL ->
        String.format(Locale.getDefault(), "%.2f", value)
    WeatherVariable.WIND_SPEED, WeatherVariable.WIND_GUSTS, WeatherVariable.PRESSURE ->
        String.format(Locale.getDefault(), "%.1f", value)
}

private fun splitDateAndHour(isoDateTime: String): Pair<String, String> {
    val parts = isoDateTime.split('T')
    if (parts.size != 2) return isoDateTime to ""
    val dateParts = parts[0].split('-')
    val shortDate = if (dateParts.size == 3) "${dateParts[2]}.${dateParts[1]}" else parts[0]
    return shortDate to parts[1]
}
