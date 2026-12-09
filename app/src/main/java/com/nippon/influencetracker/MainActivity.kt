package com.nippon.influencetracker

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nippon.influencetracker.model.AppScreen
import com.nippon.influencetracker.ui.screens.PlayerSetupScreen
import com.nippon.influencetracker.ui.screens.SplashScreen
import com.nippon.influencetracker.ui.screens.TitleScreen
import com.nippon.influencetracker.ui.screens.TrackerScreen
import com.nippon.influencetracker.ui.theme.BackgroundDarkTeal
import com.nippon.influencetracker.ui.theme.NipponInfluenceTrackerTheme
import com.nippon.influencetracker.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep screen awake while using the app on the game table
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        enableEdgeToEdge()
        // Immersive sticky system bars for distraction-free landscape tabletop use
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }

        setContent {
            NipponInfluenceTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundDarkTeal
                ) {
                    val viewModel: GameViewModel = viewModel()
                    val gameState by viewModel.gameState.collectAsState()
                    val currentScreen by viewModel.currentScreen.collectAsState()

                    when (currentScreen) {
                        AppScreen.SPLASH -> {
                            SplashScreen(
                                onSplashFinished = { viewModel.onSplashFinished() }
                            )
                        }
                        AppScreen.TITLE -> {
                            TitleScreen(
                                hasActiveGame = gameState.hasActiveGame,
                                onStartClick = { viewModel.onStartClicked() },
                                onContinueClick = { viewModel.onContinueClicked() },
                                onConfirmNewGame = { viewModel.onStartNewGameConfirmed() }
                            )
                        }
                        AppScreen.SETUP -> {
                            PlayerSetupScreen(
                                selectedColors = gameState.selectedColors,
                                onToggleColor = { color -> viewModel.togglePlayerColor(color) },
                                onPlayClick = { viewModel.startTrackingGame() },
                                onBack = { viewModel.onBackToTitle() }
                            )
                        }
                        AppScreen.TRACKER -> {
                            TrackerScreen(
                                regions = gameState.regions,
                                onAdjustInfluence = { regionIdx, entityId, delta ->
                                    viewModel.adjustInfluence(regionIdx, entityId, delta)
                                },
                                onSortRegion = { regionIdx ->
                                    viewModel.sortRegionDescending(regionIdx)
                                },
                                onBackToTitle = { viewModel.onBackToTitle() }
                            )
                        }
                    }
                }
            }
        }
    }
}
