package com.peplog.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navDeepLink
import androidx.navigation.toRoute
import com.peplog.app.MainActivityUiState
import com.peplog.app.MainViewModel
import com.peplog.app.core.model.DashboardRoute
import com.peplog.app.core.model.InsightsRoute
import com.peplog.app.core.model.MoreRoute
import com.peplog.app.core.model.OnboardingRoute
import com.peplog.app.core.model.ProtocolsRoute
import com.peplog.app.core.model.SplashRoute
import com.peplog.app.core.model.LegalRoute
import com.peplog.app.core.ui.components.AnimatedBottomBar
import com.peplog.app.core.ui.components.PepLogLoadingState
import com.peplog.app.core.ui.splash.SplashScreen
import com.peplog.app.feature.dashboard.DashboardScreen
import com.peplog.app.feature.onboarding.OnboardingScreen
import com.peplog.app.feature.reports.InsightsScreen
import com.peplog.app.feature.settings.MoreScreen
import com.peplog.app.feature.settings.LegalScreen
import com.peplog.app.core.model.ProtocolDetailRoute
import com.peplog.app.core.model.CreateProtocolRoute
import com.peplog.app.core.model.AddCompoundRoute
import com.peplog.app.feature.protocol.ProtocolListScreen
import com.peplog.app.feature.protocol.ProtocolDetailScreen
import com.peplog.app.feature.protocol.CreateProtocolScreen
import com.peplog.app.feature.protocol.AddCompoundScreen
import com.peplog.app.core.model.DailyLogRoute
import com.peplog.app.core.model.DoseHistoryRoute
import com.peplog.app.core.model.InjectionTrackerRoute
import com.peplog.app.core.model.InventoryRoute
import com.peplog.app.feature.log.DailyLogScreen
import com.peplog.app.feature.log.DoseHistoryScreen
import com.peplog.app.feature.injection.InjectionTrackerScreen
import com.peplog.app.feature.inventory.InventoryScreen
import com.peplog.app.core.model.ProgressRoute
import com.peplog.app.core.model.PhotoComparisonRoute
import com.peplog.app.core.model.BackupSettingsRoute
import com.peplog.app.feature.progress.ProgressScreen
import com.peplog.app.feature.progress.PhotoComparisonScreen
import com.peplog.app.feature.settings.BackupSettingsScreen
import com.peplog.app.feature.protocol.QuickStartScreen
import com.peplog.app.core.model.QuickStartRoute

/**
 * Main application shell managing bottom navigation bar state and transitions.
 */
@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        MainActivityUiState.Loading -> {
            PepLogLoadingState()
        }
        is MainActivityUiState.Success -> {
            AppNavigationContent(
                isOnboardingCompleted = state.isOnboardingCompleted,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun AppNavigationContent(
    isOnboardingCompleted: Boolean,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    
    // Extract current route from backstack
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route

    // Each root tab owns its header; the shell owns only the bottom tabs.
    val isRootTab = currentRoute?.let {
        it.contains("DashboardRoute") ||
            it.contains("ProtocolsRoute") ||
            it.contains("InsightsRoute") ||
            it.contains("MoreRoute")
    } == true
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            if (isRootTab) {
                AnimatedBottomBar(
                    currentRoute = currentRoute,
                    onTabSelected = { tab ->
                        navController.navigate(tab.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (isOnboardingCompleted) SplashRoute else OnboardingRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isRootTab) innerPadding else PaddingValues(0.dp))
                .consumeWindowInsets(if (isRootTab) innerPadding else PaddingValues(0.dp)),
            enterTransition = { fadeIn(animationSpec = tween(160)) },
            exitTransition = { fadeOut(animationSpec = tween(120)) },
            popEnterTransition = { fadeIn(animationSpec = tween(160)) },
            popExitTransition = { fadeOut(animationSpec = tween(120)) },
        ) {
            composable<DashboardRoute>(
                deepLinks = listOf(
                    navDeepLink { uriPattern = "peplog://dashboard" }
                )
            ) {
                val entry = navController.currentBackStackEntry
                DashboardScreen(
                    openQuickLog = entry?.savedStateHandle?.get<Boolean>("openQuickLog") == true,
                    onQuickLogOpened = { entry?.savedStateHandle?.remove<Boolean>("openQuickLog") },
                    onNavigateToCreateProtocol = { navController.navigate(CreateProtocolRoute) },
                    onNavigateToQuickStart = { navController.navigate(QuickStartRoute) },
                    onNavigateToProtocolDetail = { protocolId -> navController.navigate(ProtocolDetailRoute(protocolId)) },
                    onNavigateToInjectionSites = { navController.navigate(InjectionTrackerRoute) },
                    onNavigateToInventory = { navController.navigate(InventoryRoute) },
                    onNavigateToDailyLog = { navController.navigate(DailyLogRoute) },
                    onNavigateToHistory = { navController.navigate(DoseHistoryRoute) },
                    onLogWeight = {
                        navController.navigate(ProgressRoute)
                        navController.currentBackStackEntry?.savedStateHandle?.set("openAction", "weight")
                    },
                    onLogSymptom = {
                        navController.navigate(ProgressRoute)
                        navController.currentBackStackEntry?.savedStateHandle?.set("openAction", "symptom")
                    }
                )
            }
            
            composable<ProtocolsRoute>(
                deepLinks = listOf(
                    navDeepLink { uriPattern = "peplog://protocols" }
                )
            ) {
                ProtocolListScreen(
                    onCreateClick = { navController.navigate(CreateProtocolRoute) },
                    onProtocolClick = { id -> navController.navigate(ProtocolDetailRoute(id)) }
                )
            }
            
            composable<ProtocolDetailRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<ProtocolDetailRoute>()
                ProtocolDetailScreen(
                    protocolId = args.protocolId, 
                    onBackClick = { navController.popBackStack() }, 
                    onAddCompound = { navController.navigate(AddCompoundRoute(args.protocolId)) }
                )
            }
            
            composable<CreateProtocolRoute> {
                CreateProtocolScreen(
                    onBackClick = { navController.popBackStack() }, 
                    onProtocolCreated = { id -> 
                        navController.popBackStack()
                        navController.navigate(ProtocolDetailRoute(id)) 
                    }
                )
            }

            composable<QuickStartRoute> {
                QuickStartScreen(
                    onBackClick = {
                        val cameFromOnboarding = navController.previousBackStackEntry
                            ?.destination
                            ?.route
                            ?.contains("OnboardingRoute") == true
                        if (cameFromOnboarding) {
                            navController.navigate(DashboardRoute) {
                                popUpTo(OnboardingRoute) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.popBackStack()
                        }
                    },
                    onSetupComplete = {
                        val cameFromOnboarding = navController.previousBackStackEntry
                            ?.destination
                            ?.route
                            ?.contains("OnboardingRoute") == true
                        if (cameFromOnboarding) {
                            navController.navigate(DashboardRoute) {
                                popUpTo(OnboardingRoute) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            // The dashboard is already underneath this route.
                            navController.popBackStack()
                        }
                    },
                )
            }
            
            composable<AddCompoundRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<AddCompoundRoute>()
                AddCompoundScreen(
                    protocolId = args.protocolId, 
                    onBackClick = { navController.popBackStack() }, 
                    onCompoundAdded = { navController.popBackStack() }
                )
            }
            
            composable<DailyLogRoute> {
                DailyLogScreen()
            }
            
            composable<DoseHistoryRoute> {
                DoseHistoryScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
            
            composable<InsightsRoute>(
                deepLinks = listOf(
                    navDeepLink { uriPattern = "peplog://insights" }
                )
            ) {
                InsightsScreen()
            }
            
            composable<MoreRoute>(
                deepLinks = listOf(
                    navDeepLink { uriPattern = "peplog://more" }
                )
            ) {
                MoreScreen(
                    onNavigateToHistory = { navController.navigate(DoseHistoryRoute) },
                    onNavigateToInjection = {
                        navController.navigate(InjectionTrackerRoute)
                    },
                    onNavigateToInventory = {
                        navController.navigate(InventoryRoute)
                    },
                    onNavigateToProgress = {
                        navController.navigate(ProgressRoute)
                    },
                    onNavigateToBackupSettings = {
                        navController.navigate(BackupSettingsRoute)
                    },
                    onNavigateToPrivacyPolicy = {
                        navController.navigate(LegalRoute(type = "privacy"))
                    },
                    onNavigateToTermsOfService = {
                        navController.navigate(LegalRoute(type = "terms"))
                    }
                )
            }

            composable<InjectionTrackerRoute> {
                InjectionTrackerScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<InventoryRoute> {
                InventoryScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<ProgressRoute> {
                val entry = navController.currentBackStackEntry
                ProgressScreen(
                    openAction = entry?.savedStateHandle?.get<String>("openAction"),
                    onActionOpened = { entry?.savedStateHandle?.remove<String>("openAction") },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNavigateToPhotoComparison = { before, after ->
                        navController.navigate(PhotoComparisonRoute(beforePhotoUri = before, afterPhotoUri = after))
                    }
                )
            }

            composable<PhotoComparisonRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<PhotoComparisonRoute>()
                PhotoComparisonScreen(
                    initialBeforeUri = args.beforePhotoUri,
                    initialAfterUri = args.afterPhotoUri,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<BackupSettingsRoute> {
                BackupSettingsScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<SplashRoute> {
                SplashScreen(
                    onSplashFinished = {
                        navController.navigate(DashboardRoute) {
                            popUpTo(SplashRoute) { inclusive = true }
                        }
                    }
                )
            }

            composable<OnboardingRoute> {
                OnboardingScreen(
                    onOnboardingCompleted = {
                        navController.navigate(DashboardRoute) {
                            popUpTo(OnboardingRoute) { inclusive = true }
                        }
                    },
                    onStartSetup = { navController.navigate(QuickStartRoute) },
                    onStartLog = {
                        navController.navigate(DashboardRoute) {
                            popUpTo(OnboardingRoute) { inclusive = true }
                            launchSingleTop = true
                        }
                        navController.currentBackStackEntry?.savedStateHandle?.set("openQuickLog", true)
                    },
                )
            }

            composable<LegalRoute> { backStackEntry ->
                val args = backStackEntry.toRoute<LegalRoute>()
                LegalScreen(
                    type = args.type,
                    onNavigateBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
