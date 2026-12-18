package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.domain.model.GameMode
import com.example.localization.AppLanguages
import com.example.localization.LocalAppStrings
import com.example.ui.screens.DailyChallengeScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsLeaderboardScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.theme.BlockPuzzleProTheme
import com.example.ui.viewmodel.GameViewModel
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable object RouteHome
@Serializable data class RouteGame(val mode: String, val resume: Boolean)
@Serializable object RouteDailyChallenge
@Serializable object RouteRewards
@Serializable object RouteThemes
@Serializable data class RouteStats(val initialTab: Int = 0)
@Serializable object RouteSettings

class MainActivity : ComponentActivity() {
    private val app by lazy { application as BlockPuzzleApp }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            BlockPuzzleRoot(app = app)
        }

        // Gather UMP consent and initialize Google Mobile Ads SDK after first UI frame
        window.decorView.post {
            if (!isFinishing && !isDestroyed) {
                app.adManager.initializeWithConsent(this)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        app.soundEngine.onAppForeground()
    }

    override fun onPause() {
        super.onPause()
        app.soundEngine.onAppBackground()
    }
}

@Composable
private fun BlockPuzzleRoot(app: BlockPuzzleApp) {
    val mainViewModel: MainViewModel = viewModel(
        factory = MainViewModel.Factory(app.gameRepository, app.soundEngine, app.adManager)
    )
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val navController = rememberNavController()
    val localizedStrings = remember(mainState.prefs.languageCode) {
        AppLanguages.forCode(mainState.prefs.languageCode)
    }

    LaunchedEffect(Unit) {
        mainViewModel.toastEvent.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    CompositionLocalProvider(LocalAppStrings provides localizedStrings) {
        BlockPuzzleProTheme(themeSpec = mainState.activeTheme) {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets(0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            ) { _ ->
                Box(modifier = Modifier.fillMaxSize()) {
                    NavHost(
                        navController = navController,
                        startDestination = RouteHome
                    ) {
                        composable<RouteHome> {
                            HomeScreen(
                                uiState = mainState,
                                adManager = app.adManager,
                                onPlayNewClassic = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteGame(GameMode.CLASSIC.name, resume = false))
                                },
                                onResumeClassic = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteGame(GameMode.CLASSIC.name, resume = true))
                                },
                                onOpenDailyChallenge = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteDailyChallenge)
                                },
                                onOpenLeaderboard = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteStats(initialTab = 0))
                                },
                                onOpenStats = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteStats(initialTab = 1))
                                },
                                onOpenRewards = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteRewards)
                                },
                                onOpenThemes = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteThemes)
                                },
                                onOpenSettings = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteSettings)
                                },
                                onToggleSound = { mainViewModel.toggleSound() },
                                onToggleMusic = { mainViewModel.toggleMusic() }
                            )
                        }

                        composable<RouteGame> { backStackEntry ->
                            val route = backStackEntry.toRoute<RouteGame>()
                            val gameViewModel: GameViewModel = viewModel(
                                factory = GameViewModel.Factory(app.gameRepository, app.soundEngine, app.adManager)
                            )
                            val gameState by gameViewModel.uiState.collectAsStateWithLifecycle()

                            LaunchedEffect(route.mode, route.resume) {
                                val mode = runCatching { GameMode.valueOf(route.mode) }
                                    .getOrDefault(GameMode.CLASSIC)
                                gameViewModel.startSession(mode, resumeClassicIfAvailable = route.resume)
                            }

                            LaunchedEffect(Unit) {
                                gameViewModel.snackbarEvent.collect { msg ->
                                    snackbarHostState.showSnackbar(msg)
                                }
                            }

                            GameScreen(
                                uiState = gameState,
                                viewModel = gameViewModel,
                                soundEnabled = mainState.prefs.soundEnabled,
                                musicEnabled = mainState.prefs.musicEnabled,
                                adReady = mainState.isRewardedAdReady,
                                adManager = app.adManager,
                                onToggleSound = { mainViewModel.toggleSound() },
                                onToggleMusic = { mainViewModel.toggleMusic() },
                                onExitToHome = {
                                    app.soundEngine.playClick()
                                    navController.popBackStack(RouteHome, inclusive = false)
                                }
                            )
                        }

                        composable<RouteDailyChallenge> {
                            DailyChallengeScreen(
                                uiState = mainState,
                                adManager = app.adManager,
                                onBack = { navController.popBackStack() },
                                onStartDailyPuzzle = {
                                    app.soundEngine.playClick()
                                    navController.navigate(RouteGame(GameMode.DAILY_CHALLENGE.name, resume = false))
                                },
                                onDoubleCoinsWithAd = { activity, dateKey ->
                                    mainViewModel.doubleDailyChallengeCoinsWithAd(activity, dateKey)
                                }
                            )
                        }

                        composable<RouteRewards> {
                            RewardsScreen(
                                uiState = mainState,
                                adManager = app.adManager,
                                onBack = { navController.popBackStack() },
                                onClaimDailyLogin = { mainViewModel.claimDailyLogin() },
                                onWatchAdForBonusCoins = { activity -> mainViewModel.claimBonusCoinsWithAd(activity) },
                                onClaimMission = { mission -> mainViewModel.claimMission(mission) },
                                onClaimAchievement = { ach -> mainViewModel.claimAchievement(ach) }
                            )
                        }

                        composable<RouteThemes> {
                            ThemesScreen(
                                uiState = mainState,
                                adManager = app.adManager,
                                onBack = { navController.popBackStack() },
                                onSelectOrBuyTheme = { id -> mainViewModel.selectOrBuyTheme(id) },
                                onUnlockThemeWithAd = { activity, id -> mainViewModel.unlockThemeWithAd(activity, id) }
                            )
                        }

                        composable<RouteStats> { backStackEntry ->
                            val route = backStackEntry.toRoute<RouteStats>()
                            StatsLeaderboardScreen(
                                initialTab = route.initialTab,
                                uiState = mainState,
                                adManager = app.adManager,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable<RouteSettings> {
                            SettingsScreen(
                                uiState = mainState,
                                adManager = app.adManager,
                                onBack = { navController.popBackStack() },
                                onToggleSound = { mainViewModel.toggleSound() },
                                onToggleMusic = { mainViewModel.toggleMusic() },
                                onToggleVibration = { mainViewModel.toggleVibration() },
                                onSelectLanguage = { code -> mainViewModel.setLanguage(code) },
                                onPrivacyOptions = { activity -> mainViewModel.showPrivacyOptions(activity) },
                                onResetData = { mainViewModel.resetAllData() }
                            )
                        }
                    }
                }
            }
        }
    }
}
