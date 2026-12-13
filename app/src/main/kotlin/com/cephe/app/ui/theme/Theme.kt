package com.cephe.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val KuzeydenColorScheme = darkColorScheme(
    primary = AccentTurquoise,
    onPrimary = DarkBackground,
    primaryContainer = SelectedTurquoiseContainer,
    onPrimaryContainer = AccentTurquoise,
    secondary = RainBlue,
    onSecondary = DarkBackground,
    secondaryContainer = DarkCardVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = ModelYellow,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = TextPrimary,
    surface = DarkCard,
    onSurface = TextPrimary,
    surfaceVariant = DarkCardVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkBackground,
    surfaceContainer = DarkCard,
    surfaceContainerHigh = DarkCardVariant,
    surfaceContainerHighest = DarkCardVariant,
    outline = CardBorder,
    outlineVariant = DividerColor,
    error = AlertRed,
    onError = TextPrimary,
    errorContainer = AlertRedContainer,
    onErrorContainer = AlertRed,
)

@Composable
fun CepheTheme(
    darkTheme: Boolean = true, // Uygulama varsayılan olarak koyu temalıdır
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = KuzeydenColorScheme,
        typography = Typography,
        content = content,
    )
}
