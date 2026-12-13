package com.cephe.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.cephe.app.ui.alerts.AlertsScreen
import com.cephe.app.ui.allmetrics.AllMetricsScreen
import com.cephe.app.ui.compare.CompareModelsScreen
import com.cephe.app.ui.explore.ExploreScreen
import com.cephe.app.ui.forecast.ForecastScreen
import com.cephe.app.ui.hourly.HourlyForecastScreen
import com.cephe.app.ui.newalert.NewAlertScreen
import com.cephe.app.ui.places.PlacesScreen
import com.cephe.app.ui.radar.RadarScreen
import com.cephe.app.ui.routeweather.RouteWeatherScreen
import com.cephe.app.ui.settings.SettingsScreen
import com.cephe.app.ui.theme.AccentTurquoise
import com.cephe.app.ui.theme.SelectedTurquoiseContainer
import com.cephe.app.ui.today.TodayScreen
import kotlinx.coroutines.launch

class TopLevelBackStack<T : NavKey>(private val startKey: T) {
    private val topLevelStacks: LinkedHashMap<T, SnapshotStateList<T>> = linkedMapOf(
        startKey to mutableStateListOf(startKey),
    )

    var topLevelKey by mutableStateOf(startKey)
        private set

    val backStack: SnapshotStateList<T> = mutableStateListOf(startKey)

    private fun updateBackStack() {
        backStack.apply {
            clear()
            addAll(topLevelStacks.flatMap { it.value })
        }
    }

    fun addTopLevel(key: T) {
        if (topLevelStacks[key] == null) {
            topLevelStacks[key] = mutableStateListOf(key)
        } else {
            topLevelStacks.remove(key)?.let { stack ->
                topLevelStacks[key] = stack
            }
        }
        topLevelKey = key
        updateBackStack()
    }

    fun add(key: T) {
        if (backStack.lastOrNull() == key) return
        topLevelStacks[topLevelKey]?.add(key)
        updateBackStack()
    }

    fun removeLast(): Boolean {
        val currentStack = topLevelStacks[topLevelKey] ?: return false
        if (currentStack.size > 1) {
            currentStack.removeLastOrNull()
            updateBackStack()
            return true
        } else if (topLevelStacks.size > 1) {
            topLevelStacks.remove(topLevelKey)
            topLevelKey = topLevelStacks.keys.lastOrNull() ?: startKey
            updateBackStack()
            return true
        }
        return false
    }
}

data class TabItem(
    val route: TopLevelNavKey,
    val label: String,
    val iconResId: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CepheNavigation(modifier: Modifier = Modifier) {
    val topLevelBackStack = remember { TopLevelBackStack<NavKey>(TodayRoute) }
    val currentKey = topLevelBackStack.backStack.lastOrNull() ?: TodayRoute
    val isTopLevel = currentKey is TopLevelNavKey

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Geri kuralı: Yan menü açıkken önce menü kapanır
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    // Seçili konum adı (Varsayılan: Samandıra - Bölüm 4)
    var selectedPlaceName by remember { mutableStateOf("Samandıra") }

    val tabItems = remember {
        listOf(
            TabItem(TodayRoute, "Bugün", R.drawable.ic_today),
            TabItem(RadarRoute, "Radar", R.drawable.ic_radar),
            TabItem(ForecastRoute, "Tahmin", R.drawable.ic_forecast),
            TabItem(AlertsRoute, "Uyarılar", R.drawable.ic_nav_alerts),
        )
    }

    val topBarTitle = when (currentKey) {
        TodayRoute -> selectedPlaceName
        RadarRoute -> "Radar"
        ForecastRoute -> "Tahmin"
        AlertsRoute -> "Uyarılar"
        PlacesRoute -> "Konumlar"
        HourlyForecastRoute -> "Saatlik Tahmin"
        CompareModelsRoute -> "Model Karşılaştırması"
        NewAlertRoute -> "Yeni Uyarı"
        AllMetricsRoute -> "Tüm Ölçümler"
        RouteWeatherRoute -> "Rotada Hava"
        ExploreRoute -> "Keşfet"
        SettingsRoute -> "Ayarlar"
        else -> selectedPlaceName
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevel,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                drawerContentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                ) {
                    Text(
                        text = "Kuzeyden Hava",
                        style = MaterialTheme.typography.titleLarge,
                        color = AccentTurquoise,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Seçili Konum: $selectedPlaceName",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_explore),
                            contentDescription = "Keşfet",
                        )
                    },
                    label = { Text("Keşfet (11)") },
                    selected = currentKey == ExploreRoute,
                    onClick = {
                        scope.launch { drawerState.close() }
                        topLevelBackStack.add(ExploreRoute)
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = SelectedTurquoiseContainer,
                        selectedIconColor = AccentTurquoise,
                        selectedTextColor = AccentTurquoise,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_settings),
                            contentDescription = "Ayarlar",
                        )
                    },
                    label = { Text("Ayarlar (12)") },
                    selected = currentKey == SettingsRoute,
                    onClick = {
                        scope.launch { drawerState.close() }
                        topLevelBackStack.add(SettingsRoute)
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = SelectedTurquoiseContainer,
                        selectedIconColor = AccentTurquoise,
                        selectedTextColor = AccentTurquoise,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )

                NavigationDrawerItem(
                    icon = {
                        Icon(
                            painter = painterResource(R.drawable.ic_location),
                            contentDescription = "Konumlar",
                        )
                    },
                    label = { Text("Konum Seç (05)") },
                    selected = currentKey == PlacesRoute,
                    onClick = {
                        scope.launch { drawerState.close() }
                        topLevelBackStack.add(PlacesRoute)
                    },
                    colors = NavigationDrawerItemDefaults.colors(
                        selectedContainerColor = SelectedTurquoiseContainer,
                        selectedIconColor = AccentTurquoise,
                        selectedTextColor = AccentTurquoise,
                    ),
                    modifier = Modifier.padding(horizontal = 12.dp),
                )
            }
        },
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = topBarTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        navigationIcon = {
                            if (isTopLevel) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_menu),
                                        contentDescription = "Yan Menü",
                                    )
                                }
                            } else {
                                IconButton(onClick = { topLevelBackStack.removeLast() }) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_arrow_back),
                                        contentDescription = "Geri",
                                    )
                                }
                            }
                        },
                        actions = {
                            // Konum simgesi tüm sekmelerde Konumlar ekranını (05) açar
                            IconButton(onClick = { topLevelBackStack.add(PlacesRoute) }) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_location),
                                    contentDescription = "Konumlar",
                                    tint = AccentTurquoise,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground,
                            navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                            actionIconContentColor = AccentTurquoise,
                        ),
                    )
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            },
            bottomBar = {
                if (isTopLevel) {
                    Column {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            tabItems.forEach { item ->
                                val selected = item.route == topLevelBackStack.topLevelKey
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { topLevelBackStack.addTopLevel(item.route) },
                                    icon = {
                                        Icon(
                                            painter = painterResource(item.iconResId),
                                            contentDescription = item.label,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = AccentTurquoise,
                                        selectedTextColor = AccentTurquoise,
                                        indicatorColor = SelectedTurquoiseContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavDisplay(
                backStack = topLevelBackStack.backStack,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                onBack = { topLevelBackStack.removeLast() },
                entryProvider = entryProvider {
                    entry<TodayRoute> {
                        TodayScreen(
                            onNavigateToRadar = { topLevelBackStack.addTopLevel(RadarRoute) },
                            onNavigateToHourly = { topLevelBackStack.add(HourlyForecastRoute) },
                            onNavigateToAllMetrics = { topLevelBackStack.add(AllMetricsRoute) },
                        )
                    }
                    entry<RadarRoute> {
                        RadarScreen(
                            onNavigateToRoute = { topLevelBackStack.add(RouteWeatherRoute) },
                        )
                    }
                    entry<ForecastRoute> {
                        ForecastScreen(
                            onNavigateToHourly = { topLevelBackStack.add(HourlyForecastRoute) },
                            onNavigateToCompare = { topLevelBackStack.add(CompareModelsRoute) },
                        )
                    }
                    entry<AlertsRoute> {
                        AlertsScreen()
                    }
                    entry<PlacesRoute> {
                        PlacesScreen()
                    }
                    entry<HourlyForecastRoute> {
                        HourlyForecastScreen(
                            onNavigateToCompare = { topLevelBackStack.add(CompareModelsRoute) },
                        )
                    }
                    entry<CompareModelsRoute> {
                        CompareModelsScreen(
                            onNavigateToHourly = { topLevelBackStack.add(HourlyForecastRoute) },
                        )
                    }
                    entry<NewAlertRoute> {
                        NewAlertScreen(
                            onSaveAlert = { topLevelBackStack.removeLast() },
                        )
                    }
                    entry<AllMetricsRoute> {
                        AllMetricsScreen()
                    }
                    entry<RouteWeatherRoute> {
                        RouteWeatherScreen()
                    }
                    entry<ExploreRoute> {
                        ExploreScreen()
                    }
                    entry<SettingsRoute> {
                        SettingsScreen()
                    }
                },
            )
        }
    }
}
