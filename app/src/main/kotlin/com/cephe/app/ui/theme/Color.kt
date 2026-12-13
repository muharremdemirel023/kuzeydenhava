package com.cephe.app.ui.theme

import androidx.compose.ui.graphics.Color

// Kuzeyden Hava Tasarım Sistemi - Koyu Tema Renk Tanımları (Bölüm 3)
val DarkBackground = Color(0xFF0A1627)
val DarkCard = Color(0xFF14263C)
val DarkCardVariant = Color(0xFF1B2F49)
val TextPrimary = Color(0xFFF6FAFF)
val TextSecondary = Color(0xFFA9BDD3)
val AccentTurquoise = Color(0xFF64E1D0)
val RainBlue = Color(0xFF76B6FF)
val ModelYellow = Color(0xFFFFCE77)

// Düşük opaklıklı / koyu turkuaz tonu (seçili sekme ve seçili kart zemini için)
val SelectedTurquoiseContainer = Color(0xFF143836)
val SelectedTurquoiseBorder = Color(0xFF235A56)

// Çerçeve ve Ayırıcılar
val CardBorder = Color(0xFF1E344F)
val DividerColor = Color(0xFF192C44)

// Hava olayları ve uyarı renkleri
val LightningYellow = Color(0xFFFFD166)
val HailCyan = Color(0xFF4EEBFB)
val AlertRed = Color(0xFFFF6B6B)
val AlertRedContainer = Color(0xFF3D1B22)

// Eski referanslar için geriye dönük uyumluluk
val NavyBackground = DarkBackground
val NavySurface = DarkCard
val NavySurfaceLow = DarkBackground
val NavySurfaceHigh = DarkCardVariant
val NavySurfaceHighest = Color(0xFF223A5B)
val NavyOutline = CardBorder
val NavyOutlineVariant = DividerColor

val ColdBluePrimary = AccentTurquoise
val ColdBlueOnPrimary = DarkBackground
val ColdBluePrimaryContainer = SelectedTurquoiseContainer
val ColdBlueOnPrimaryContainer = AccentTurquoise

val ColdBlueSecondary = RainBlue
val ColdBlueOnSecondary = DarkBackground
val ColdBlueSecondaryContainer = DarkCardVariant
val ColdBlueOnSecondaryContainer = TextPrimary

val IceTealTertiary = AccentTurquoise
val IceTealOnTertiary = DarkBackground
val IceTealTertiaryContainer = SelectedTurquoiseContainer
val IceTealOnTertiaryContainer = AccentTurquoise

val TextPrimaryDark = TextPrimary
val TextSecondaryDark = TextSecondary

val ErrorDark = AlertRed
val OnErrorDark = TextPrimary
val ErrorContainerDark = AlertRedContainer
val OnErrorContainerDark = AlertRed

object ModelColors {
    val EcmwfIfs = AccentTurquoise   // Düz turkuaz çizgi (ECMWF)
    val Gfs = ModelYellow            // Kesikli sarı çizgi (GFS)
    val Icon = RainBlue              // Mavi (ICON)
}

object ConsensusColors {
    val High = AccentTurquoise
    val Medium = ModelYellow
    val Low = AlertRed
}
