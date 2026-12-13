package com.cephe.app.ui.today

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.RainBlue
import com.cephe.app.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun WeatherDial(
    temperatureDisplay: String, // "8°"
    conditionText: String,     // "Çok bulutlu"
    feelsLikeText: String,     // "Hissedilen 6°"
    modifier: Modifier = Modifier,
    fillProgressRatio: Float = 0.65f, // Mavi tiklerle dolu bölüm oranı
    selectedAngleDegree: Float = -60f, // Seçili saati gösteren halkanın üstündeki nokta
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Tik çizgileri ve nokta halkası Canvas çizimi
        val activeColor = RainBlue
        val inactiveColor = Color(0xFF1F334D)
        val indicatorDotColor = AccentTurquoise

        Canvas(modifier = Modifier.size(220.dp)) {
            val centerPx = Offset(size.width / 2f, size.height / 2f)
            val radiusPx = size.width / 2f - 16.dp.toPx()

            val tickCount = 48
            val fillTicks = (tickCount * fillProgressRatio).toInt()

            for (i in 0 until tickCount) {
                val angleDeg = (i * (360f / tickCount)) - 90f
                val angleRad = Math.toRadians(angleDeg.toDouble())

                val innerRadius = radiusPx - 10.dp.toPx()
                val outerRadius = radiusPx

                val start = Offset(
                    (centerPx.x + innerRadius * cos(angleRad)).toFloat(),
                    (centerPx.y + innerRadius * sin(angleRad)).toFloat(),
                )
                val end = Offset(
                    (centerPx.x + outerRadius * cos(angleRad)).toFloat(),
                    (centerPx.y + outerRadius * sin(angleRad)).toFloat(),
                )

                val color = if (i < fillTicks) activeColor else inactiveColor
                val strokeWidth = if (i < fillTicks) 3.dp.toPx() else 2.dp.toPx()

                drawLine(
                    color = color,
                    start = start,
                    end = end,
                    strokeWidth = strokeWidth,
                )
            }

            // Halkanın üstünde seçili saati gösteren vurgulu nokta
            val dotRad = Math.toRadians(selectedAngleDegree.toDouble())
            val dotCenter = Offset(
                (centerPx.x + radiusPx * cos(dotRad)).toFloat(),
                (centerPx.y + radiusPx * sin(dotRad)).toFloat(),
            )
            drawCircle(
                color = indicatorDotColor,
                radius = 6.dp.toPx(),
                center = dotCenter,
            )
        }

        // Kadran Ortası Metinleri (Ana Sıcaklık 64 sp)
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = temperatureDisplay,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = conditionText,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = feelsLikeText,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )
        }
    }
}
