package com.cephe.app.ui.newalert

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.CardBorder
import com.cephe.app.ui.theme.DarkBackground
import com.cephe.app.ui.theme.DarkCard
import com.cephe.app.ui.theme.SelectedTurquoiseContainer
import com.cephe.app.ui.theme.TextSecondary

@Composable
fun NewAlertScreen(
    onSaveAlert: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NewAlertViewModel = hiltViewModel(),
) {
    val formState by viewModel.formState.collectAsStateWithLifecycle()

    val eventTypes = listOf("Yağış", "Yıldırım", "Don")
    val timeOptions = listOf("15 dk", "30 dk", "1 saat")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        // Konum
        Text(text = "Konum", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(4.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkCard),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = formState.locationName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(16.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Hava Olayı
        Text(text = "Hava olayı", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            eventTypes.forEachIndexed { index, event ->
                SegmentedButton(
                    selected = event == formState.eventType,
                    onClick = { viewModel.updateEventType(event) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = eventTypes.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = SelectedTurquoiseContainer,
                        activeContentColor = AccentTurquoise,
                        inactiveContainerColor = DarkCard,
                        inactiveContentColor = TextSecondary,
                    ),
                ) {
                    Text(event, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Ne kadar önce haber verelim?
        Text(text = "Ne kadar önce haber verelim?", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            timeOptions.forEachIndexed { index, timeOpt ->
                SegmentedButton(
                    selected = timeOpt == formState.notifyBefore,
                    onClick = { viewModel.updateNotifyBefore(timeOpt) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = timeOptions.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = SelectedTurquoiseContainer,
                        activeContentColor = AccentTurquoise,
                        inactiveContainerColor = DarkCard,
                        inactiveContentColor = TextSecondary,
                    ),
                ) {
                    Text(timeOpt, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Canlı Önizleme Kartı
        Text(text = "Önizleme", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, AccentTurquoise, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = SelectedTurquoiseContainer),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text(
                text = formState.previewText,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = AccentTurquoise,
                modifier = Modifier.padding(16.dp),
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Alt Buton: Uyarıyı kaydet
        Button(
            onClick = {
                viewModel.saveRule(onSaved = onSaveAlert)
            },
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
                text = "Uyarıyı kaydet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
