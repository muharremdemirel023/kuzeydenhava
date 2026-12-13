package com.cephe.app.ui.allmetrics

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.TextSecondary

data class MetricItem(
    val title: String,
    val value: String,
    val description: String,
)

@Composable
fun AllMetricsScreen(
    modifier: Modifier = Modifier,
    viewModel: AllMetricsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is AllMetricsUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is AllMetricsUiState.Success -> {
                val w = state.weather
                val metrics = listOf(
                    MetricItem("Rüzgâr", "${w.windSpeedKmh} km/sa", "Kuzeyden (${w.windDirection})"),
                    MetricItem("Hamle", "${w.windGustKmh} km/sa", "En yüksek hız"),
                    MetricItem("Nem", "%${w.humidityPct}", "Bağıl nem"),
                    MetricItem("Basınç", "${w.pressureHpa} hPa", "Deniz seviyesi"),
                    MetricItem("Görüş", "${w.visibilityKm} km", "Yatay görüş"),
                    MetricItem("UV indeksi", "${w.uvIndex}", "Düşük"),
                    MetricItem("PM2.5", "${w.pm25} µg/m³", "İnce parçacık"),
                    MetricItem("Zemin", "${w.groundTempC}°", "Yüzey sıcaklığı"),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    Text(
                        text = "${state.placeName} • ${w.lastUpdated}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // 2 sütunlu kartlar
                    val chunked = metrics.chunked(2)
                    chunked.forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { metric ->
                                Card(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text(
                                            text = metric.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextSecondary,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = metric.value,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = metric.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary,
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
