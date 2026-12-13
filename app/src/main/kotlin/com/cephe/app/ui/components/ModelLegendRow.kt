package com.cephe.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cephe.app.R
import com.cephe.app.domain.model.WeatherModel
import com.cephe.app.ui.theme.ModelColors
import java.util.Locale

fun WeatherModel.lineColor(): Color = when (this) {
    WeatherModel.ECMWF_IFS -> ModelColors.EcmwfIfs
    WeatherModel.ECMWF_AIFS -> ModelColors.EcmwfAifs
    WeatherModel.GFS -> ModelColors.Gfs
    WeatherModel.ICON -> ModelColors.Icon
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModelLegendRow(
    models: List<WeatherModel>,
    valuesByModel: Map<WeatherModel, Double?>,
    unitLabel: String,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        models.forEach { model ->
            val value = valuesByModel[model]
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(3.dp)
                            .background(
                                color = model.lineColor(),
                                shape = RoundedCornerShape(2.dp),
                            ),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(model.labelResId),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (valuesByModel.isNotEmpty()) {
                    val formatted = if (value != null) {
                        String.format(Locale.getDefault(), "%.1f%s", value, unitLabel)
                    } else {
                        stringResource(R.string.value_missing)
                    }
                    Text(
                        text = formatted,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}
