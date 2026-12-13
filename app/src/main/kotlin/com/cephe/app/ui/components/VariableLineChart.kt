package com.cephe.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.cephe.app.domain.HourlyConsensusPoint
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.domain.model.WeatherVariable
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun VariableLineChart(
    variable: WeatherVariable,
    timesIso: List<String>,
    seriesByModel: Map<WeatherModel, List<Double?>>,
    models: List<WeatherModel>,
    hourlyConsensus: List<HourlyConsensusPoint>,
    selectedHourIndex: Int?,
    onSelectHour: (Int?) -> Unit,
    chartContentDescription: String,
    modifier: Modifier = Modifier,
) {
    val textMeasurer = rememberTextMeasurer()
    val axisTextStyle = MaterialTheme.typography.labelSmall.copy(
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val bandFillColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.11f)
    val bandHatchColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
    val crosshairColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
    val backgroundColor = MaterialTheme.colorScheme.background

    val bounds = remember(seriesByModel, models, variable) {
        val values = models.flatMap { model -> seriesByModel[model].orEmpty() }.filterNotNull()
        if (values.isEmpty()) {
            0.0 to 10.0
        } else {
            val minData = values.min()
            val maxData = values.max()
            val rawMin = if (variable.isNonNegative) {
                0.0
            } else {
                floor(minData - 1.0)
            }
            val minSpan = when (variable) {
                WeatherVariable.PRECIPITATION, WeatherVariable.SNOWFALL -> 2.0
                else -> 4.0
            }
            val rawMax = max(ceil(maxData + if (variable.isNonNegative) 0.5 else 1.0), rawMin + minSpan)
            rawMin to rawMax
        }
    }

    val totalPoints = timesIso.size
    val dayMarkers = remember(timesIso) {
        timesIso.mapIndexedNotNull { index, iso ->
            if (iso.endsWith("T00:00")) {
                index to formatShortDate(iso)
            } else {
                null
            }
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .semantics { contentDescription = chartContentDescription }
            .pointerInput(totalPoints) {
                if (totalPoints <= 1) return@pointerInput
                val leftPadPx = 42.dp.toPx()
                val rightPadPx = 12.dp.toPx()
                val plotWidth = (size.width - leftPadPx - rightPadPx).coerceAtLeast(1f)

                fun xToIndex(x: Float): Int {
                    val ratio = ((x - leftPadPx) / plotWidth).coerceIn(0f, 1f)
                    return (ratio * (totalPoints - 1)).roundToInt().coerceIn(0, totalPoints - 1)
                }

                detectTapGestures { offset ->
                    onSelectHour(xToIndex(offset.x))
                }
            }
            .pointerInput(totalPoints) {
                if (totalPoints <= 1) return@pointerInput
                val leftPadPx = 42.dp.toPx()
                val rightPadPx = 12.dp.toPx()
                val plotWidth = (size.width - leftPadPx - rightPadPx).coerceAtLeast(1f)

                fun xToIndex(x: Float): Int {
                    val ratio = ((x - leftPadPx) / plotWidth).coerceIn(0f, 1f)
                    return (ratio * (totalPoints - 1)).roundToInt().coerceIn(0, totalPoints - 1)
                }

                detectHorizontalDragGestures(
                    onDragStart = { offset -> onSelectHour(xToIndex(offset.x)) },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        onSelectHour(xToIndex(change.position.x))
                    },
                )
            },
    ) {
        if (totalPoints == 0) return@Canvas

        val leftPad = 42.dp.toPx()
        val rightPad = 12.dp.toPx()
        val topPad = 12.dp.toPx()
        val bottomPad = 26.dp.toPx()

        val plotWidth = (size.width - leftPad - rightPad).coerceAtLeast(1f)
        val plotHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)
        val plotBottom = topPad + plotHeight

        val (minBound, maxBound) = bounds
        val valueSpan = max(0.5, maxBound - minBound)

        fun indexToX(index: Int): Float =
            leftPad + (index.toFloat() / max(1, totalPoints - 1)) * plotWidth

        fun valueToY(value: Double): Float =
            plotBottom - (((value - minBound) / valueSpan).toFloat() * plotHeight)

        // Yatay ızgara çizgileri ve Y ekseni etiketleri
        val gridSteps = 4
        for (step in 0..gridSteps) {
            val fraction = step.toFloat() / gridSteps
            val y = plotBottom - fraction * plotHeight
            val axisValue = minBound + fraction * valueSpan
            drawLine(
                color = gridColor,
                start = Offset(leftPad, y),
                end = Offset(leftPad + plotWidth, y),
                strokeWidth = 1.dp.toPx(),
            )
            val labelText = formatAxisValue(variable, axisValue)
            val labelLayout = textMeasurer.measure(text = labelText, style = axisTextStyle)
            drawText(
                textLayoutResult = labelLayout,
                topLeft = Offset(
                    x = (leftPad - labelLayout.size.width - 6.dp.toPx()).coerceAtLeast(0f),
                    y = (y - labelLayout.size.height / 2f).coerceIn(0f, size.height - labelLayout.size.height),
                ),
            )
        }

        // Sıcaklıkta 0°C referans çizgisi
        if (variable == WeatherVariable.TEMPERATURE && 0.0 in minBound..maxBound) {
            val zeroY = valueToY(0.0)
            drawLine(
                color = gridColor.copy(alpha = 0.9f),
                start = Offset(leftPad, zeroY),
                end = Offset(leftPad + plotWidth, zeroY),
                strokeWidth = 1.2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
            )
        }

        // Gün ayracı dikey çizgileri ve tarih etiketleri
        val minLabelGapPx = 46.dp.toPx()
        var lastLabelX = -Float.MAX_VALUE
        dayMarkers.forEach { (index, label) ->
            val x = indexToX(index)
            drawLine(
                color = gridColor.copy(alpha = 0.55f),
                start = Offset(x, topPad),
                end = Offset(x, plotBottom),
                strokeWidth = 0.8.dp.toPx(),
            )
            if (x - lastLabelX >= minLabelGapPx) {
                val dateLayout = textMeasurer.measure(text = label, style = axisTextStyle)
                val labelX = (x - dateLayout.size.width / 2f)
                    .coerceIn(leftPad, (leftPad + plotWidth - dateLayout.size.width).coerceAtLeast(leftPad))
                drawText(
                    textLayoutResult = dateLayout,
                    topLeft = Offset(labelX, plotBottom + 6.dp.toPx()),
                )
                lastLabelX = x
            }
        }

        // Model çizgileri arasındaki belirsizlik taralı bandı (min–max aralığı)
        if (hourlyConsensus.isNotEmpty()) {
            val upperPoints = ArrayList<Offset>()
            val lowerPoints = ArrayList<Offset>()
            val hatchSpacingPx = 10.dp.toPx()
            val hatchStrokePx = 1.dp.toPx()

            fun flushBandSegment() {
                if (upperPoints.size >= 2) {
                    val bandPath = Path().apply {
                        moveTo(upperPoints.first().x, upperPoints.first().y)
                        for (idx in 1 until upperPoints.size) {
                            lineTo(upperPoints[idx].x, upperPoints[idx].y)
                        }
                        for (idx in lowerPoints.lastIndex downTo 0) {
                            lineTo(lowerPoints[idx].x, lowerPoints[idx].y)
                        }
                        close()
                    }
                    drawPath(path = bandPath, color = bandFillColor)

                    val minBandX = upperPoints.first().x
                    val maxBandX = upperPoints.last().x
                    clipPath(path = bandPath) {
                        var startX = minBandX - plotHeight
                        while (startX <= maxBandX + plotHeight) {
                            drawLine(
                                color = bandHatchColor,
                                start = Offset(startX, plotBottom),
                                end = Offset(startX + plotHeight, topPad),
                                strokeWidth = hatchStrokePx,
                            )
                            startX += hatchSpacingPx
                        }
                    }
                }
                upperPoints.clear()
                lowerPoints.clear()
            }

            for (i in 0 until minOf(totalPoints, hourlyConsensus.size)) {
                val point = hourlyConsensus[i]
                val minVal = point.minValue
                val maxVal = point.maxValue
                if (minVal != null && maxVal != null && point.stdDev != null) {
                    val x = indexToX(i)
                    upperPoints.add(Offset(x, valueToY(maxVal)))
                    lowerPoints.add(Offset(x, valueToY(minVal)))
                } else {
                    flushBandSegment()
                }
            }
            flushBandSegment()
        }

        // Her model için çizgi serisi
        val strokeWidthPx = 2.3.dp.toPx()
        models.forEach { model ->
            val values = seriesByModel[model].orEmpty()
            val path = Path()
            var hasSegment = false

            for (i in 0 until totalPoints) {
                val value = values.getOrNull(i)
                if (value == null) {
                    hasSegment = false
                    continue
                }
                val x = indexToX(i)
                val y = valueToY(value)
                if (!hasSegment) {
                    path.moveTo(x, y)
                    hasSegment = true
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = model.lineColor(),
                style = Stroke(
                    width = strokeWidthPx,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                ),
            )
        }

        // Seçili saat göstergesi
        val selected = selectedHourIndex?.coerceIn(0, totalPoints - 1)
        if (selected != null) {
            val x = indexToX(selected)
            drawLine(
                color = crosshairColor,
                start = Offset(x, topPad),
                end = Offset(x, plotBottom),
                strokeWidth = 1.4.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f)),
            )
            models.forEach { model ->
                val value = seriesByModel[model]?.getOrNull(selected) ?: return@forEach
                val y = valueToY(value)
                drawCircle(
                    color = backgroundColor,
                    radius = 5.dp.toPx(),
                    center = Offset(x, y),
                )
                drawCircle(
                    color = model.lineColor(),
                    radius = 3.5.dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }
    }
}

private fun formatAxisValue(variable: WeatherVariable, value: Double): String = when (variable) {
    WeatherVariable.TEMPERATURE -> "${value.roundToInt()}°"
    WeatherVariable.PRECIPITATION, WeatherVariable.SNOWFALL -> {
        if (value == value.roundToInt().toDouble()) {
            value.roundToInt().toString()
        } else {
            String.format(Locale.getDefault(), "%.1f", value)
        }
    }
    else -> value.roundToInt().toString()
}

private fun formatShortDate(isoDateTime: String): String {
    val datePart = isoDateTime.substringBefore('T')
    val parts = datePart.split('-')
    return if (parts.size == 3) {
        "${parts[2]}.${parts[1]}"
    } else {
        datePart
    }
}
