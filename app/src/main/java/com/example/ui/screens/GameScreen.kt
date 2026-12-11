package com.example.ui.screens

import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.game.GameEngine
import com.example.game.HudSnapshot
import com.example.game.MissionConfig
import com.example.game.MissionResult
import com.example.renderer.IgiGlRenderer
import com.example.ui.components.SatelliteMapOverlay
import com.example.ui.components.ScopeAndHudOverlays
import com.example.ui.components.TouchControlsLayer
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.BunkerSurface
import com.example.ui.theme.KlaxonRed
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun GameScreen(
    mission: MissionConfig,
    hud: HudSnapshot,
    engine: GameEngine,
    isPaused: Boolean,
    showMapComputer: Boolean,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onToggleMap: () -> Unit,
    onRestart: () -> Unit,
    onAbortToHq: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler {
        when {
            showMapComputer -> onToggleMap()
            isPaused -> onResume()
            hud.missionResult == MissionResult.PLAYING -> onPause()
            else -> onAbortToHq()
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var glViewRef by remember { mutableStateOf<GLSurfaceView?>(null) }

    DisposableEffect(lifecycleOwner, glViewRef) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> glViewRef?.onResume()
                Lifecycle.Event.ON_PAUSE -> glViewRef?.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(modifier = modifier.fillMaxSize().background(TacticalObsidian)) {
        // 3D OpenGL ES 2.0 World Surface (tuned for smooth 60 FPS)
        AndroidView(
            factory = { ctx ->
                GLSurfaceView(ctx).apply {
                    setEGLContextClientVersion(2)
                    setEGLConfigChooser(8, 8, 8, 8, 16, 0)
                    preserveEGLContextOnPause = true
                    setRenderer(IgiGlRenderer(engine))
                    renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    glViewRef = this
                }
            },
            modifier = Modifier.fillMaxSize(),
        )

        if (hud.missionResult == MissionResult.PLAYING) {
            ScopeAndHudOverlays(
                hud = hud,
                onPauseClick = onPause,
            )

            if (!isPaused && !showMapComputer) {
                TouchControlsLayer(
                    hud = hud,
                    engine = engine,
                    onOpenMap = onToggleMap,
                )
            }
        }

        if (showMapComputer && hud.missionResult == MissionResult.PLAYING) {
            SatelliteMapOverlay(
                mission = mission,
                hud = hud,
                onClose = onToggleMap,
            )
        }

        if (isPaused && hud.missionResult == MissionResult.PLAYING) {
            PauseModal(
                mission = mission,
                onResume = onResume,
                onOpenMap = {
                    onResume()
                    onToggleMap()
                },
                onRestart = onRestart,
                onAbort = onAbortToHq,
            )
        }

        if (hud.missionResult != MissionResult.PLAYING) {
            DebriefingModal(
                hud = hud,
                onRestart = onRestart,
                onReturnHq = onAbortToHq,
            )
        }
    }
}

@Composable
private fun PauseModal(
    mission: MissionConfig,
    onResume: () -> Unit,
    onOpenMap: () -> Unit,
    onRestart: () -> Unit,
    onAbort: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalObsidian.copy(alpha = 0.80f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = BunkerSlate,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, PhosphorGreen.copy(alpha = 0.6f)),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("MISSION PAUSED", style = MaterialTheme.typography.headlineMedium, color = PhosphorGreen)
                Text(mission.title, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                Spacer(Modifier.height(4.dp))

                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = PhosphorGreen, contentColor = TacticalObsidian),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("resume_ops_button"),
                ) {
                    Text("RESUME OPS", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onOpenMap,
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                ) {
                    Text("SATELLITE MAP", color = TextPrimary)
                }
                OutlinedButton(
                    onClick = onRestart,
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("restart_mission_button"),
                ) {
                    Text("RESTART MISSION", color = TacticalAmber)
                }
                OutlinedButton(
                    onClick = onAbort,
                    border = BorderStroke(1.dp, KlaxonRed.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("abort_mission_button"),
                ) {
                    Text("ABORT TO HQ", color = KlaxonRed)
                }
            }
        }
    }
}

@Composable
private fun DebriefingModal(
    hud: HudSnapshot,
    onRestart: () -> Unit,
    onReturnHq: () -> Unit,
) {
    val isVictory = hud.missionResult == MissionResult.VICTORY
    val accent = if (isVictory) PhosphorGreen else KlaxonRed
    val accuracy = if (hud.shotsFired > 0) ((hud.shotsHit * 100f) / hud.shotsFired).toInt() else 0
    val grade = when {
        !isVictory -> "F"
        hud.alarmsTriggered == 0 && hud.elapsedSeconds < 240f -> "S"
        hud.alarmsTriggered <= 1 -> "A"
        else -> "B"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TacticalObsidian.copy(alpha = 0.88f)),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            color = BunkerSlate,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.5.dp, accent),
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (isVictory) "MISSION ACCOMPLISHED" else "OPERATIVE KIA",
                    style = MaterialTheme.typography.headlineMedium,
                    color = accent,
                )
                Text(
                    text = "${hud.missionCodeName} // ${hud.missionTitle}",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                )

                Surface(
                    color = BunkerSurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        StatRow("TACTICAL GRADE", grade, accent)
                        StatRow("MISSION TIME", formatSec(hud.elapsedSeconds.toInt()), TextPrimary)
                        StatRow("HOSTILES NEUTRALIZED", "${hud.kills} (${hud.headshots} HS)", TextPrimary)
                        StatRow("SHOT ACCURACY", "$accuracy%", TextPrimary)
                        StatRow("ALARMS TRIGGERED", "${hud.alarmsTriggered}", if (hud.alarmsTriggered == 0) PhosphorGreen else TacticalAmber)
                    }
                }

                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onReturnHq,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = TacticalObsidian),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("debrief_hq_button"),
                ) {
                    Text(if (isVictory) "RETURN TO HQ" else "MISSION SELECT", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onRestart,
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("debrief_retry_button"),
                ) {
                    Text("REPLAY OPERATION", color = TextPrimary)
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = valueColor)
    }
}
