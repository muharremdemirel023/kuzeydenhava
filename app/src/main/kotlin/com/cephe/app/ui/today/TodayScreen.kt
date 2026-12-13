package com.cephe.app.ui.today

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun TodayScreen(
    onNavigateToRadar: () -> Unit,
    onNavigateToHourly: () -> Unit,
    onNavigateToAllMetrics: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TodayViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is TodayUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is TodayUiState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            is TodayUiState.Success -> {
                val data = state.data
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Üst: Küçük büyük harfli etiket (örn. "İSTANBUL • 13 ARALIK")
                    Text(
                        text = data.headerLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextSecondary,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // WeatherDial (Ana Kadran)
                    WeatherDial(
                        temperatureDisplay = "${data.currentTemp}°",
                        conditionText = data.conditionText,
                        feelsLikeText = "Hissedilen ${data.feelsLikeTemp}°",
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Yağış Mesajı Kartı
                    RainSummaryCard(
                        message = data.rainMessage,
                        onNavigateToRadar = onNavigateToRadar,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Saatlik Tahmin Şeridi
                    HourStrip(
                        items = data.hourlyStrip,
                        selectedTimeKey = data.selectedTimeKey,
                        onTimeSelected = { timeKey -> viewModel.selectTime(timeKey) },
                        onNavigateToHourly = onNavigateToHourly,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // İki Ölçüm Kartı ve Alt Güncelleme Satırı
                    MetricGrid(
                        windDisplay = "${data.windSpeedKmh} km/sa • ${data.windDirection}",
                        humidityDisplay = "%${data.humidityPct}",
                        lastUpdated = data.lastUpdated,
                        onNavigateToAllMetrics = onNavigateToAllMetrics,
                    )
                }
            }
        }
    }
}
