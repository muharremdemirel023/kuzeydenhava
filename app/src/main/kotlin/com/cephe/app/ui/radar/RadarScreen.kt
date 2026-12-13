package com.cephe.app.ui.radar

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cephe.app.R
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.DarkBackground
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.SelectedTurquoiseContainer
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun RadarScreen(
    onNavigateToRoute: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RadarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is RadarUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is RadarUiState.Success -> {
                val layers = listOf("Yağış", "Yıldırım", "Dolu")

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    // Katman Sekmeleri (Yağış, Yıldırım, Dolu)
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        layers.forEachIndexed { index, layerName ->
                            SegmentedButton(
                                selected = layerName == state.selectedLayer,
                                onClick = { viewModel.selectLayer(layerName) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = layers.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = SelectedTurquoiseContainer,
                                    activeContentColor = AccentTurquoise,
                                    inactiveContainerColor = DarkCard,
                                    inactiveContentColor = TextSecondary,
                                ),
                            ) {
                                Text(layerName, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // MapCanvas (Harita ve Radar)
                    MapCanvas(
                        timeLabel = state.frame.timeLabel,
                        scaleLabel = state.frame.scaleLabel,
                        spots = state.frame.spots,
                        onMapTap = { },
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Kontroller: Oynat Düğmesi ve Zaman Çizgisi Slider
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                // Oynat Düğmesi (Turkuaz Daire)
                                IconButton(
                                    onClick = { viewModel.togglePlayback() },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(AccentTurquoise, CircleShape),
                                ) {
                                    Icon(
                                        painter = painterResource(if (state.isPlaying) R.drawable.ic_close else R.drawable.ic_today),
                                        contentDescription = if (state.isPlaying) "Durdur" else "Oynat",
                                        tint = DarkBackground,
                                    )
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Tahmin • +30 dk",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AccentTurquoise,
                                    )
                                    Slider(
                                        value = state.timeSliderVal,
                                        onValueChange = { viewModel.updateSlider(it) },
                                        valueRange = 0f..180f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = AccentTurquoise,
                                            activeTrackColor = AccentTurquoise,
                                            inactiveTrackColor = CardBorder,
                                        ),
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text("13.00", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text("Şimdi", style = MaterialTheme.typography.bodySmall, color = AccentTurquoise, fontWeight = FontWeight.Bold)
                                        Text("17.30", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // "Rotada hava / Rota seç" Kartı
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                            .clickable { onNavigateToRoute() },
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "Rotada hava",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Güzergâh boyunca tahminleri gör / Rota seç",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_places),
                                contentDescription = "Rotada Hava",
                                tint = AccentTurquoise,
                            )
                        }
                    }
                }
            }
        }
    }
}
