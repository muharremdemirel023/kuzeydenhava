package com.cephe.app

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface TopLevelNavKey : NavKey {
    val title: String
}

@Serializable
data object TodayRoute : TopLevelNavKey {
    override val title: String = "Bugün"
}

@Serializable
data object RadarRoute : TopLevelNavKey {
    override val title: String = "Radar"
}

@Serializable
data object ForecastRoute : TopLevelNavKey {
    override val title: String = "Tahmin"
}

@Serializable
data object AlertsRoute : TopLevelNavKey {
    override val title: String = "Uyarılar"
}

@Serializable
data object PlacesRoute : NavKey

@Serializable
data object HourlyForecastRoute : NavKey

@Serializable
data object CompareModelsRoute : NavKey

@Serializable
data object NewAlertRoute : NavKey

@Serializable
data object AllMetricsRoute : NavKey

@Serializable
data object RouteWeatherRoute : NavKey

@Serializable
data object ExploreRoute : NavKey

@Serializable
data object SettingsRoute : NavKey

val MAIN_TABS: List<TopLevelNavKey> = listOf(
    TodayRoute,
    RadarRoute,
    ForecastRoute,
    AlertsRoute,
)
