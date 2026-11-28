package com.example.ui.navigation

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.PulseClickApp
import com.example.R
import com.example.engine.OverlayEngineBridge
import com.example.engine.PulseAccessibilityService
import com.example.ui.screens.CockpitScreen
import com.example.ui.screens.ProfilesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AcidLime
import com.example.ui.theme.AmberWarn
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.HudBorder
import com.example.ui.theme.ObsidianBase
import com.example.ui.theme.SlateDeep
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.CockpitViewModel
import com.example.ui.viewmodel.ProfilesViewModel
import com.example.ui.viewmodel.SettingsViewModel

object PulseRoutes {
    const val COCKPIT = "cockpit"
    const val PROFILES = "profiles"
    const val SETTINGS = "settings"
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val PulseNavTabs = listOf(
    NavTab(
        route = PulseRoutes.COCKPIT,
        labelRes = R.string.nav_cockpit,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard,
        testTag = "nav_cockpit_tab"
    ),
    NavTab(
        route = PulseRoutes.PROFILES,
        labelRes = R.string.nav_profiles,
        selectedIcon = Icons.Filled.Bookmarks,
        unselectedIcon = Icons.Outlined.Bookmarks,
        testTag = "nav_profiles_tab"
    ),
    NavTab(
        route = PulseRoutes.SETTINGS,
        labelRes = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
        testTag = "nav_settings_tab"
    )
)

@Composable
fun PulseAppRoot() {
    val context = LocalContext.current
    val app = context.applicationContext as PulseClickApp

    val cockpitViewModel: CockpitViewModel = viewModel(
        factory = CockpitViewModel.Factory(app.profileRepository, app.settingsDataStore)
    )
    val profilesViewModel: ProfilesViewModel = viewModel(
        factory = ProfilesViewModel.Factory(app.profileRepository)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(app.settingsDataStore)
    )

    val cockpitState by cockpitViewModel.uiState.collectAsStateWithLifecycle()
    val profilesState by profilesViewModel.uiState.collectAsStateWithLifecycle()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val enabled = isAccessibilityServiceEnabled(context)
        if (!enabled && OverlayEngineBridge.serviceConnected.value) {
            OverlayEngineBridge.setServiceConnected(false)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val openAccessibility: () -> Unit = {
        runCatching {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(SlateDeep, ObsidianBase),
                    radius = 1600f
                )
            )
    ) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavigationRail) {
                    NavigationBar(
                        containerColor = SlateDeep,
                        contentColor = CyanPulse,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        PulseNavTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(tab.labelRes)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag(tab.testTag),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CyanPulse,
                                    selectedTextColor = CyanPulse,
                                    indicatorColor = CyanPulse.copy(alpha = 0.16f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavigationRail) {
                    NavigationRail(
                        containerColor = SlateDeep,
                        contentColor = CyanPulse,
                        modifier = Modifier
                            .fillMaxHeight()
                            .border(width = 1.dp, color = HudBorder)
                            .padding(vertical = 14.dp, horizontal = 4.dp),
                        header = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(bottom = 18.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(CyanPulse.copy(alpha = 0.16f))
                                        .border(1.5.dp, CyanPulse, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TouchApp,
                                        contentDescription = stringResource(R.string.app_name),
                                        tint = CyanPulse,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Text(
                                    text = "PULSE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanPulse
                                )
                            }
                        }
                    ) {
                        PulseNavTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            val label = stringResource(tab.labelRes)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = label
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier
                                    .padding(vertical = 4.dp)
                                    .testTag(tab.testTag),
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = CyanPulse,
                                    selectedTextColor = CyanPulse,
                                    indicatorColor = CyanPulse.copy(alpha = 0.18f),
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                )
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        val primaryFav = cockpitState.favoriteProfiles.firstOrNull()
                        if (primaryFav != null) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .padding(bottom = 10.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AmberWarn.copy(alpha = 0.16f))
                                    .border(1.dp, AmberWarn, RoundedCornerShape(12.dp))
                                    .clickable {
                                        cockpitViewModel.loadFavoriteProfile(primaryFav)
                                        navigateToTab(PulseRoutes.COCKPIT)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 8.dp)
                                    .testTag("rail_favorite_shortcut")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "Abrir favorito ${primaryFav.name}",
                                    tint = AmberWarn,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "FAV.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberWarn
                                )
                            }
                        }

                        // Live Engine Pill at bottom of tablet rail
                        val pillColor = if (cockpitState.serviceConnected) AcidLime else AmberWarn
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(CarbonCard)
                                .border(1.dp, pillColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(pillColor)
                            )
                            Text(
                                text = if (cockpitState.serviceConnected) "ATIVO" else "INAT.",
                                style = MaterialTheme.typography.labelSmall,
                                color = pillColor
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = PulseRoutes.COCKPIT,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    composable(PulseRoutes.COCKPIT) {
                        CockpitScreen(
                            state = cockpitState,
                            onOpenAccessibility = openAccessibility,
                            onSelectMode = cockpitViewModel::selectMode,
                            onSetTargetCycles = cockpitViewModel::setTargetCycles,
                            onAddTap = cockpitViewModel::addTapStep,
                            onAddSwipe = cockpitViewModel::addSwipeStep,
                            onMoveStep = cockpitViewModel::moveStep,
                            onDeleteStep = cockpitViewModel::removeStepAt,
                            onUpdateStep = cockpitViewModel::updateStep,
                            onToggleHud = cockpitViewModel::toggleHud,
                            onToggleRun = cockpitViewModel::toggleRun,
                            onToggleTargetsVisibility = cockpitViewModel::toggleTargetsVisibility,
                            onToggleSimulation = cockpitViewModel::toggleSimulation,
                            onLoadFavorite = cockpitViewModel::loadFavoriteProfile,
                            onNavigateToProfiles = { navigateToTab(PulseRoutes.PROFILES) },
                            onSaveProfile = cockpitViewModel::saveCurrentProfile,
                            onClearSaveBanner = cockpitViewModel::clearSaveBanner
                        )
                    }

                    composable(PulseRoutes.PROFILES) {
                        ProfilesScreen(
                            state = profilesState,
                            onSearchChange = profilesViewModel::onSearchQueryChange,
                            onFilterChange = profilesViewModel::onFilterChange,
                            onLoadProfile = { profile ->
                                profilesViewModel.loadProfile(profile, launchHudIfReady = false)
                                navigateToTab(PulseRoutes.COCKPIT)
                            },
                            onToggleFavorite = profilesViewModel::toggleFavorite,
                            onDuplicateProfile = profilesViewModel::duplicateProfile,
                            onUpdateFullProfile = profilesViewModel::updateFullProfile,
                            onDeleteProfile = profilesViewModel::deleteProfile,
                            onCreateProfile = { name, cat, mode, intervalMs, durationMs, isFavorite, w, h ->
                                profilesViewModel.createNewProfile(
                                    name = name,
                                    category = cat,
                                    mode = mode,
                                    intervalMs = intervalMs,
                                    durationMs = durationMs,
                                    isFavorite = isFavorite,
                                    screenWidthPx = w,
                                    screenHeightPx = h
                                )
                                navigateToTab(PulseRoutes.COCKPIT)
                            }
                        )
                    }

                    composable(PulseRoutes.SETTINGS) {
                        SettingsScreen(
                            state = settingsState,
                            onOrbSizeChange = settingsViewModel::setOrbSize,
                            onTargetOpacityChange = settingsViewModel::setTargetOpacity,
                            onSnapToEdgeChange = settingsViewModel::setSnapToEdge,
                            onLockOrbPositionChange = settingsViewModel::setLockOrbPosition,
                            onShowNeonTrailsChange = settingsViewModel::setShowNeonTrails,
                            onVibrationChange = settingsViewModel::setVibrationFeedback,
                            onDefaultTapIntervalChange = settingsViewModel::setDefaultTapInterval,
                            onDefaultSwipeDurationChange = settingsViewModel::setDefaultSwipeDuration,
                            onOpenAccessibility = openAccessibility
                        )
                    }
                }
            }
        }
    }
}

private fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val expected = ComponentName(context, PulseAccessibilityService::class.java).flattenToString()
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    return enabledServices.split(':').any { it.equals(expected, ignoreCase = true) }
}
