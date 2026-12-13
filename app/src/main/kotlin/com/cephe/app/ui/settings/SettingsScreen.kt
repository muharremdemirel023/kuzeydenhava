package com.cephe.app.ui.settings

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.cephe.app.ui.theme.DarkCardVariant
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        when (val state = uiState) {
            is KuzeydenSettingsUiState.Loading -> {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = AccentTurquoise,
                )
            }
            is KuzeydenSettingsUiState.Success -> {
                val s = state.settings

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp),
                ) {
                    // KİŞİSELLEŞTİRME
                    Text("Kişiselleştirme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SettingRowItem("Profil", s.profile)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))
                            SettingRowItem("Birimler", "${s.tempUnit}, ${s.windUnit}, mm")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))
                            SettingRowItem("Dil", s.lang)
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // GÖRÜNÜM
                    Text("Görünüm", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SettingRowItem("Tema", s.theme)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))
                            SettingRowItem("Ana ekran", "Kadran ve liste")
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))
                            SettingSwitchItem("Hareketi azalt", s.reduceMotion) { enabled ->
                                viewModel.toggleReduceMotion(enabled)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // İZİNLER VE VERİ
                    Text("İzinler ve Veri", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth().border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = DarkCard),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SettingRowItem("Konum", s.locationMode)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = CardBorder.copy(alpha = 0.5f))
                            SettingSwitchItem("Bildirimler", s.notificationsEnabled) { enabled ->
                                viewModel.toggleNotifications(enabled)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingRowItem(title: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back), // Right arrow
                contentDescription = title,
                tint = TextSecondary,
            )
        }
    }
}

@Composable
private fun SettingSwitchItem(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onBackground)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = DarkBackground,
                checkedTrackColor = AccentTurquoise,
                uncheckedThumbColor = TextSecondary,
                uncheckedTrackColor = DarkCardVariant,
            ),
        )
    }
}
