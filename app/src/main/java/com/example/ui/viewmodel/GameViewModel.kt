package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.TacticalAudioEngine
import com.example.data.MissionRepository
import com.example.data.ProgressRepository
import com.example.data.TacticalPreferences
import com.example.game.GameEngine
import com.example.game.HudSnapshot
import com.example.game.MissionConfig
import com.example.game.MissionResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppScreen {
    MENU,
    BRIEFING,
    PLAYING,
    SETTINGS,
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val progressRepo = ProgressRepository(application)
    val audioEngine = TacticalAudioEngine()
    val gameEngine = GameEngine(audioEngine)

    val preferences: StateFlow<TacticalPreferences> = progressRepo.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, TacticalPreferences())

    val hudState: StateFlow<HudSnapshot> = gameEngine.hudState

    private val _currentScreen = MutableStateFlow(AppScreen.MENU)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedMission = MutableStateFlow(MissionRepository.missions.first())
    val selectedMission: StateFlow<MissionConfig> = _selectedMission.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _showMapComputer = MutableStateFlow(false)
    val showMapComputer: StateFlow<Boolean> = _showMapComputer.asStateFlow()

    private var recordedVictoryForSession = false

    init {
        viewModelScope.launch {
            preferences.collect { prefs ->
                gameEngine.aimSensitivity = prefs.aimSensitivity
                gameEngine.aimAssistEnabled = prefs.aimAssistEnabled
                audioEngine.isMuted = !prefs.soundEnabled
            }
        }
        viewModelScope.launch {
            hudState.collect { snap ->
                if (snap.missionResult == MissionResult.VICTORY && !recordedVictoryForSession) {
                    recordedVictoryForSession = true
                    progressRepo.recordMissionVictory(snap.missionId, snap.elapsedSeconds.toInt())
                }
            }
        }
    }

    fun openBriefing(missionId: Int) {
        _selectedMission.value = MissionRepository.getMission(missionId)
        _currentScreen.value = AppScreen.BRIEFING
    }

    fun openQuickContinue() {
        val completed = preferences.value.completedMissions
        val next = MissionRepository.missions.firstOrNull { !completed.contains(it.id) }
            ?: MissionRepository.missions.first()
        openBriefing(next.id)
    }

    fun openSettings() {
        _currentScreen.value = AppScreen.SETTINGS
    }

    fun backToMenu() {
        _isPaused.value = false
        _showMapComputer.value = false
        gameEngine.isPaused = false
        _currentScreen.value = AppScreen.MENU
    }

    fun deployMission(missionId: Int = _selectedMission.value.id) {
        val cfg = MissionRepository.getMission(missionId)
        _selectedMission.value = cfg
        recordedVictoryForSession = false
        _isPaused.value = false
        _showMapComputer.value = false
        audioEngine.start()
        gameEngine.loadMission(cfg)
        _currentScreen.value = AppScreen.PLAYING
    }

    fun restartMission() {
        deployMission(_selectedMission.value.id)
    }

    fun pauseGame() {
        _isPaused.value = true
        gameEngine.isPaused = true
        gameEngine.isFiringHeld = false
    }

    fun resumeGame() {
        _isPaused.value = false
        if (!_showMapComputer.value) {
            gameEngine.isPaused = false
        }
    }

    fun toggleMapComputer() {
        val next = !_showMapComputer.value
        _showMapComputer.value = next
        gameEngine.isPaused = next || _isPaused.value
        if (next) gameEngine.isFiringHeld = false
    }

    fun saveSettings(sensitivity: Float, aimAssist: Boolean, soundEnabled: Boolean) {
        viewModelScope.launch {
            progressRepo.updateSettings(sensitivity, aimAssist, soundEnabled)
        }
    }

    fun onLifecyclePause() {
        if (_currentScreen.value == AppScreen.PLAYING && hudState.value.missionResult == MissionResult.PLAYING) {
            pauseGame()
        }
        audioEngine.stop()
    }

    fun onLifecycleResume() {
        if (_currentScreen.value == AppScreen.PLAYING) {
            audioEngine.start()
        }
    }

    override fun onCleared() {
        audioEngine.stop()
        super.onCleared()
    }
}
