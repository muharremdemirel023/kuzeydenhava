package com.cephe.app.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.AlertRed
import com.cephe.app.ui.theme.AlertRedContainer

@Composable
fun PermissionBanner(
    message: String = "Bildirim izni kapalı. Canlı uyarı almak için sistem ayarlarından bildirimlere izin verin.",
    onOpenSettingsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, AlertRed, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = AlertRedContainer),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onOpenSettingsClick) {
                Text(
                    text = "Ayarlar",
                    style = MaterialTheme.typography.labelLarge,
                    color = AccentTurquoise,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
