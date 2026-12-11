package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.BriefingScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.MainMenuScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.ProjectIgiTheme
import com.example.ui.viewmodel.AppScreen
import com.example.ui.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            ProjectIgiTheme {
                val screen by viewModel.currentScreen.collectAsStateWithLifecycle()
                val prefs by viewModel.preferences.collectAsStateWithLifecycle()
                val mission by viewModel.selectedMission.collectAsStateWithLifecycle()
                val hud by viewModel.hudState.collectAsStateWithLifecycle()
                val isPaused by viewModel.isPaused.collectAsStateWithLifecycle()
                val showMap by viewModel.showMapComputer.collectAsStateWithLifecycle()

                when (screen) {
                    AppScreen.MENU -> MainMenuScreen(
                        preferences = prefs,
                        onContinueCampaign = { viewModel.openQuickContinue() },
                        onSelectMission = { id -> viewModel.openBriefing(id) },
                        onOpenSettings = { viewModel.openSettings() },
                    )
                    AppScreen.BRIEFING -> BriefingScreen(
                        mission = mission,
                        onDeploy = { viewModel.deployMission(mission.id) },
                        onBack = { viewModel.backToMenu() },
                    )
                    AppScreen.PLAYING -> GameScreen(
                        mission = mission,
                        hud = hud,
                        engine = viewModel.gameEngine,
                        isPaused = isPaused,
                        showMapComputer = showMap,
                        onPause = { viewModel.pauseGame() },
                        onResume = { viewModel.resumeGame() },
                        onToggleMap = { viewModel.toggleMapComputer() },
                        onRestart = { viewModel.restartMission() },
                        onAbortToHq = { viewModel.backToMenu() },
                    )
                    AppScreen.SETTINGS -> SettingsScreen(
                        preferences = prefs,
                        onSave = { sens, assist, sound ->
                            viewModel.saveSettings(sens, assist, sound)
                        },
                        onBack = { viewModel.backToMenu() },
                    )
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onLifecyclePause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onLifecycleResume()
    }
}
