package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MissionRepository
import com.example.data.TacticalPreferences
import com.example.game.MissionConfig
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.BunkerSurface
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MainMenuScreen(
    preferences: TacticalPreferences,
    onContinueCampaign: () -> Unit,
    onSelectMission: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val missions = MissionRepository.missions
    val completedCount = preferences.completedMissions.size

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalObsidian),
    ) {
        // Atmospheric Cold War Base Hero Background
        Image(
            painter = painterResource(id = R.drawable.img_igi_briefing_hero_1797022792786),
            contentDescription = "Project IGI military compound backdrop",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            TacticalObsidian.copy(alpha = 0.72f),
                            TacticalObsidian.copy(alpha = 0.86f),
                            TacticalObsidian.copy(alpha = 0.97f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            // Top Command Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "I.G.I. MOBILE OPS // DAVID JONES",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorGreen,
                    )
                    Text(
                        text = "PROJECT IGI",
                        style = MaterialTheme.typography.displayLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "I'M GOING IN — STEALTH TACTICAL FPS",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalAmber,
                    )
                }

                Surface(
                    color = BunkerSlate.copy(alpha = 0.88f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.size(48.dp).testTag("settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Tactical settings",
                            tint = TextPrimary,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Primary Campaign Action Card
            Surface(
                color = BunkerSlate.copy(alpha = 0.90f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.2.dp, PhosphorGreen.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CAMPAIGN PROGRESS: $completedCount / ${missions.size} OPS",
                            style = MaterialTheme.typography.labelMedium,
                            color = PhosphorGreen,
                        )
                        Spacer(Modifier.height(4.dp))
                        val nextMission = missions.firstOrNull { !preferences.completedMissions.contains(it.id) }
                        Text(
                            text = when {
                                completedCount == 0 -> "Ready for Insertion — Trainyard"
                                nextMission == null -> "All 14 Operations Cleared"
                                else -> "Next Target: ${nextMission.title}"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(
                        onClick = onContinueCampaign,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PhosphorGreen,
                            contentColor = TacticalObsidian,
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        modifier = Modifier.height(48.dp).testTag("continue_campaign_button"),
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("PLAY", fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Text(
                text = "SELECT OPERATION (ALL ${missions.size} MISSIONS)",
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary,
            )
            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 12.dp),
            ) {
                items(missions, key = { it.id }) { mission ->
                    MissionListCard(
                        mission = mission,
                        isCompleted = preferences.completedMissions.contains(mission.id),
                        bestTimeSec = preferences.bestTimesSec[mission.id],
                        onClick = { onSelectMission(mission.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MissionListCard(
    mission: MissionConfig,
    isCompleted: Boolean,
    bestTimeSec: Int?,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = BunkerSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(
            1.dp,
            if (isCompleted) PhosphorGreen.copy(alpha = 0.55f) else TacticalBorder,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("mission_card_${mission.id}"),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isCompleted) PhosphorGreen.copy(alpha = 0.16f) else BunkerSlate),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Shield,
                    contentDescription = null,
                    tint = if (isCompleted) PhosphorGreen else TacticalAmber,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = mission.codeName,
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalAmber,
                    )
                    if (bestTimeSec != null) {
                        Text(
                            text = "BEST ${formatSec(bestTimeSec)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PhosphorGreen,
                        )
                    }
                }
                Text(
                    text = mission.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                )
                Text(
                    text = "${mission.location} • ${mission.enemies.size} Hostiles • ${mission.cameras.size} CCTV",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Open briefing",
                tint = PhosphorGreen,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

fun formatSec(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return "%02d:%02d".format(m, s)
}
