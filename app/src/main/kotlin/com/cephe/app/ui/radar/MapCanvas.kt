package com.cephe.app.ui.radar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cephe.app.domain.model.RadarSpot
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.DarkBackground
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.TextPrimary
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun MapCanvas(
    timeLabel: String,
    scaleLabel: String,
    spots: List<RadarSpot>,
    onMapTap: (Offset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = DarkCard),
        shape = RoundedCornerShape(16.dp),
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Sahte Harita ve Isı Lekeleri Çizimi
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onMapTap(Offset.Zero) },
            ) {
                val w = size.width
                val h = size.height

                // Arka plan koyu harita zemini
                drawRect(color = Color(0xFF0F1E33))

                // Çizgi yollar (sahte harita yolları)
                val roadColor = Color(0xFF1B3150)
                drawLine(roadColor, Offset(0f, h * 0.3f), Offset(w, h * 0.4f), strokeWidth = 3.dp.toPx())
                drawLine(roadColor, Offset(w * 0.2f, 0f), Offset(w * 0.8f, h), strokeWidth = 4.dp.toPx())
                drawLine(roadColor, Offset(0f, h * 0.7f), Offset(w, h * 0.65f), strokeWidth = 3.dp.toPx())
                drawLine(roadColor, Offset(w * 0.5f, 0f), Offset(w * 0.4f, h), strokeWidth = 2.dp.toPx())

                // Radar Isı Lekeleri (mavi -> yeşil -> sarı -> kırmızı)
                spots.forEach { spot ->
                    val spotCenter = Offset(spot.xRatio * w, spot.yRatio * h)
                    val baseRadius = 45.dp.toPx() * spot.intensity

                    val spotBrush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFFFF4D4D).copy(alpha = 0.85f * spot.intensity), // Kırmızı
                            0.4f to Color(0xFFFFCE77).copy(alpha = 0.7f * spot.intensity),  // Sarı
                            0.7f to Color(0xFF56E0C8).copy(alpha = 0.5f * spot.intensity),  // Yeşil
                            1.0f to Color(0xFF76B6FF).copy(alpha = 0.0f),                   // Mavi şeffaf
                        ),
                        center = spotCenter,
                        radius = baseRadius,
                    )
                    drawCircle(brush = spotBrush, radius = baseRadius, center = spotCenter)
                }

                // Mahalle Etiketleri (Bakırköy, Beşiktaş, Kadıköy, Samandıra)
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#A9BDD3")
                    textSize = 28f
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText("Bakırköy", w * 0.15f, h * 0.35f, paint)
                drawContext.canvas.nativeCanvas.drawText("Beşiktaş", w * 0.45f, h * 0.25f, paint)
                drawContext.canvas.nativeCanvas.drawText("Kadıköy", w * 0.55f, h * 0.55f, paint)

                // Seçili konum noktası (Samandıra)
                val samandiraPos = Offset(w * 0.72f, h * 0.45f)
                val activePaint = android.graphics.Paint().apply {
                    color = android.graphics.Color.parseColor("#64E1D0")
                    textSize = 32f
                    isFakeBoldText = true
                    isAntiAlias = true
                }
                drawContext.canvas.nativeCanvas.drawText("• Samandıra", samandiraPos.x, samandiraPos.y, activePaint)
            }

            // Sol üst zaman etiketi ("14.30 • +30 dk")
            Box(
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart)
                    .clip(RoundedCornerShape(8.dp))
                    .background(DarkBackground.copy(alpha = 0.85f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = timeLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                )
            }

            // Altta renk ölçeği şeridi (Hafif ... Kuvvetli)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(DarkBackground.copy(alpha = 0.85f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Hafif", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(scaleLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF76B6FF), // Mavi
                                    Color(0xFF56E0C8), // Yeşil / Turkuaz
                                    Color(0xFFFFCE77), // Sarı
                                    Color(0xFFFF4D4D), // Kırmızı
                                ),
                            ),
                        ),
                )
            }
        }
    }
}
