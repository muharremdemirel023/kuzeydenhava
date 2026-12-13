package com.cephe.app.ui.hourly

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.DarkBackground
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.RainBlue
import com.cephe.app.ui.theme.SelectedTurquoiseContainer
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun HourlyForecastScreen(
    onNavigateToCompare: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HourlyViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is HourlyUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is HourlyUiState.Success -> {
                val dayTabs = listOf("Bugün", "Yarın", "Salı")

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    // Sekmeler (Bugün, Yarın, Salı)
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        dayTabs.forEachIndexed { index, tabName ->
                            SegmentedButton(
                                selected = tabName == state.selectedDayTab,
                                onClick = { viewModel.selectDayTab(tabName) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = dayTabs.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = SelectedTurquoiseContainer,
                                    activeContentColor = AccentTurquoise,
                                    inactiveContainerColor = DarkCard,
                                    inactiveContentColor = TextSecondary,
                                ),
                            ) {
                                Text(tabName, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "${state.placeName} • 13 Aralık",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tablo Başlığı
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            .background(DarkCard)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Saat", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Sıc.", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Yağış", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.weight(1f))
                        Text("Rüzgâr", style = MaterialTheme.typography.labelLarge, color = TextSecondary, modifier = Modifier.weight(1.5f))
                    }

                    HorizontalDivider(color = CardBorder)

                    // Tablo Satırları
                    state.rows.forEach { row ->
                        val bg = if (row.isSelected) SelectedTurquoiseContainer else DarkBackground
                        val rainColor = if (row.rainValMm > 0.0) AccentTurquoise else TextSecondary

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(bg)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(row.hourLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(row.tempDisplay, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Text(row.rainDisplay, style = MaterialTheme.typography.bodyMedium, color = rainColor, fontWeight = if (row.rainValMm > 0) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                            Text(row.windDisplay, style = MaterialTheme.typography.bodyMedium, color = TextSecondary, modifier = Modifier.weight(1.5f))
                        }
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Yağış, ilgili saat için beklenen toplamdır.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Alt Buton: Modelleri karşılaştır
                    Button(
                        onClick = onNavigateToCompare,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentTurquoise,
                            contentColor = DarkBackground,
                        ),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Text(
                            text = "Modelleri karşılaştır",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
