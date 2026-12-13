package com.cephe.app.ui.alerts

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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun AlertsScreen(
    onNavigateToRadar: () -> Unit = {},
    onNavigateToNewAlert: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AlertsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is KuzeydenAlertsUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is KuzeydenAlertsUiState.Success -> {
                val tabs = listOf("Aktif", "Kurallar", "Geçmiş")

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    // Sekmeler (Aktif, Kurallar, Geçmiş)
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth(),
                    ) {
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

                    // İzin Uyarısı
                    if (!state.isPermissionGranted) {
                        PermissionBanner()
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Aktif Olay Kartları
                    if (state.selectedTab == "Aktif") {
                        Text(
                            text = "Aktif Uyarılar",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (state.activeAlerts.isEmpty()) {
                            Text(
                                text = "Bu konum için aktif uyarı yok",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        } else {
                            state.activeAlerts.forEach { alert ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                                    colors = CardDefaults.cardColors(containerColor = DarkCard),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = alert.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            Text(
                                                text = alert.locationTime,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = alert.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = AccentTurquoise,
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End,
                                        ) {
                                            TextButton(onClick = onNavigateToRadar) {
                                                Text(
                                                    text = "Radarda aç >",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = AccentTurquoise,
                                                )
                                            }
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            }
                        }
                    }

                    // Kurallar Sekmesi / Bölümü
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Bu konum için kurallar",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            state.rules.forEachIndexed { index, rule ->
                                RuleSwitch(
                                    title = rule.title,
                                    subtitle = rule.subtitle,
                                    checked = rule.isEnabled,
                                    onCheckedChange = { isChecked ->
                                        viewModel.toggleRule(rule.id, isChecked)
                                    },
                                )
                                if (index < state.rules.size - 1) {
                                    HorizontalDivider(color = CardBorder.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Dolu Turkuaz Buton: Yeni uyarı oluştur
                    Button(
                        onClick = onNavigateToNewAlert,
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
                            text = "Yeni uyarı oluştur",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
