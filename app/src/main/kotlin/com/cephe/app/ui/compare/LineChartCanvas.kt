package com.cephe.app.ui.compare

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.ModelYellow
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun LineChartCanvas(
    hours: List<String>,
    ecmwfValues: List<Double>,
    gfsValues: List<Double>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Saatlik yağış / mm",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .padding(bottom = 24.dp, top = 8.dp, start = 8.dp, end = 8.dp),
        ) {
            val widthPx = size.width
            val heightPx = size.height

            val maxVal = 3.0f // 0 - 3 mm
            val stepX = widthPx / (hours.size - 1).coerceAtLeast(1)

            // Izgara çizgileri (Grid lines)
            val gridLevels = listOf(0.0f, 1.0f, 2.0f, 3.0f)
            gridLevels.forEach { level ->
                val y = heightPx - (level / maxVal * heightPx)
                drawLine(
                    color = CardBorder,
                    start = Offset(0f, y),
                    end = Offset(widthPx, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            // ECMWF Düz Turkuaz Çizgi (Solid Stroke)
            val ecmwfPath = Path()
            ecmwfValues.forEachIndexed { i, valDouble ->
                val x = i * stepX
                val y = heightPx - (valDouble.toFloat() / maxVal * heightPx)
                if (i == 0) ecmwfPath.moveTo(x, y) else ecmwfPath.lineTo(x, y)
            }
            drawPath(
                path = ecmwfPath,
                color = AccentTurquoise,
                style = Stroke(width = 3.dp.toPx()),
            )

            // GFS Kesikli Sarı Çizgi (Dashed Stroke - Zorunlu Erişilebilirlik Kuralı)
            val gfsPath = Path()
            gfsValues.forEachIndexed { i, valDouble ->
                val x = i * stepX
                val y = heightPx - (valDouble.toFloat() / maxVal * heightPx)
                if (i == 0) gfsPath.moveTo(x, y) else gfsPath.lineTo(x, y)
            }
            drawPath(
                path = gfsPath,
                color = ModelYellow,
                style = Stroke(
                    width = 3.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f),
                ),
            )

            // Nokta İşaretçileri (Data points)
            ecmwfValues.forEachIndexed { i, valDouble ->
                val x = i * stepX
                val y = heightPx - (valDouble.toFloat() / maxVal * heightPx)
                drawCircle(color = AccentTurquoise, radius = 4.dp.toPx(), center = Offset(x, y))
            }
            gfsValues.forEachIndexed { i, valDouble ->
                val x = i * stepX
                val y = heightPx - (valDouble.toFloat() / maxVal * heightPx)
                drawCircle(color = ModelYellow, radius = 4.dp.toPx(), center = Offset(x, y))
            }
        }
    }
}
