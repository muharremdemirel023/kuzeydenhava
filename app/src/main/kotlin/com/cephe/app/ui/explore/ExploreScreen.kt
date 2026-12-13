package com.cephe.app.ui.explore

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.RainBlue
import com.cephe.app.ui.theme.SelectedTurquoiseContainer
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun ExploreScreen(
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is ExploreUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is ExploreUiState.Success -> {
                val tabs = listOf("Sıralama", "Rekorlar", "Trendler")
                val filters = listOf("Yağış", "Sıcak", "Soğuk", "Rüzgâr")
                val d = state.data

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    // Sekmeler
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        tabs.forEachIndexed { index, tabName ->
                            SegmentedButton(
                                selected = tabName == state.selectedTab,
                                onClick = { viewModel.selectTab(tabName) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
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
                        text = d.subtitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Filtre Butonları
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        filters.forEachIndexed { index, filterName ->
                            SegmentedButton(
                                selected = filterName == state.selectedFilter,
                                onClick = { viewModel.selectFilter(filterName) },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = filters.size),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = SelectedTurquoiseContainer,
                                    activeContentColor = AccentTurquoise,
                                    inactiveContainerColor = DarkCard,
                                    inactiveContentColor = TextSecondary,
                                ),
                            ) {
                                Text(filterName, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = d.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Yatay Çubuklu Sıralama Listesi (Rize 28, Trabzon 25, İstanbul 16...)
                    val maxVal = (d.items.maxOfOrNull { it.rainValMm } ?: 30).coerceAtLeast(1)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            d.items.forEach { item ->
                                val barRatio = item.rainValMm.toFloat() / maxVal.toFloat()
                                val isHighlighted = item.isHighlighted
                                val barColor = if (isHighlighted) AccentTurquoise else RainBlue

                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "${item.rank}  ${item.city}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isHighlighted) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isHighlighted) AccentTurquoise else MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = item.rainDisplay,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = barColor,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(CardBorder),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(barRatio)
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(barColor),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Alt Kart: İstanbul rekorları
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = d.recordsTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "En yüksek günlük yağış rekoru: 125 mm (2009)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }
    }
}
