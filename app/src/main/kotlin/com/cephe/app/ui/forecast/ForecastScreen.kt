package com.cephe.app.ui.forecast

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cephe.app.R
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.SelectedTurquoiseContainer
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun ForecastScreen(
    onNavigateToHourly: () -> Unit,
    onNavigateToCompare: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ForecastViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is ForecastUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is ForecastUiState.Success -> {
                val summary = state.summary
                val tabs = listOf("Sıcaklık", "Yağış", "Rüzgâr")

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    // Segmented Sekmeler (Sıcaklık, Yağış, Rüzgâr)
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        tabs.forEachIndexed { index, tabName ->
                            SegmentedButton(
                                selected = tabName == state.selectedTab,
                                onClick = { viewModel.selectModeTab(tabName) },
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

                    // Önümüzdeki 7 Gün Çubuk Grafiği Kartı
                    SevenDayChart(
                        summaryMessage = summary.summaryMessage,
                        days = summary.days,
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Günlük Satırlar
                    Text(
                        text = "Günlük Detaylar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    summary.days.forEach { dayItem ->
                        DailyForecastRow(
                            item = dayItem,
                            onRowClick = onNavigateToHourly,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // "Modelleri karşılaştır / ECMWF ve GFS" kartı
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp))
                            .clickable { onNavigateToCompare() },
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
                                    text = "Modelleri karşılaştır",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "ECMWF ve GFS model tahminlerini kıyasla",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary,
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_compare),
                                contentDescription = "Model Karşılaştırma",
                                tint = AccentTurquoise,
                            )
                        }
                    }
                }
            }
        }
    }
}
