package com.cephe.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp

enum class FrontStyle {
    COLD,
    WARM,
    OCCLUDED,
    STATIONARY,
}

/**
 * Hava haritasındaki cephe sembollerinden (soğuk cephe üçgenleri ve sıcak cephe
 * yarım daireleri) esinlenen ince bölüm ayırıcı çizgi.
 */
@Composable
fun FrontDivider(
    modifier: Modifier = Modifier,
    style: FrontStyle = FrontStyle.COLD,
    color: Color = MaterialTheme.colorScheme.outline,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp),
    ) {
        val baseY = size.height / 2f
        drawLine(
            color = color,
            start = Offset(0f, baseY),
            end = Offset(size.width, baseY),
            strokeWidth = 1.dp.toPx(),
        )

        val stepPx = 28.dp.toPx()
        val symbolRadius = 3.2.dp.toPx()
        var x = stepPx * 0.6f
        var index = 0
        while (x + symbolRadius < size.width) {
            val drawTriangle = when (style) {
                FrontStyle.COLD -> true
                FrontStyle.WARM -> false
                FrontStyle.OCCLUDED, FrontStyle.STATIONARY -> index % 2 == 0
            }
            if (drawTriangle) {
                val tipY = baseY - symbolRadius * 1.15f
                val path = Path().apply {
                    moveTo(x - symbolRadius, baseY)
                    lineTo(x + symbolRadius, baseY)
                    lineTo(x, tipY)
                    close()
                }
                drawPath(path = path, color = color)
            } else {
                val arcPointsUp = style != FrontStyle.STATIONARY
                val startAngle = if (arcPointsUp) 180f else 0f
                val arcTopY = if (arcPointsUp) baseY - symbolRadius else baseY
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(x - symbolRadius, arcTopY),
                    size = Size(symbolRadius * 2f, symbolRadius * 2f),
                )
            }
            x += stepPx
            index++
        }
    }
}
