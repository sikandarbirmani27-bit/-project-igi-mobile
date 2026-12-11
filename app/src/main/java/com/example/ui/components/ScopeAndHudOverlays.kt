package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.AlertLevel
import com.example.game.HudSnapshot
import com.example.ui.theme.ArmorCyan
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.KlaxonRed
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScopeAndHudOverlays(
    hud: HudSnapshot,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Damage Vignette Flash
        if (hud.damageFlashAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(KlaxonRed.copy(alpha = hud.damageFlashAlpha * 0.42f)),
            )
        }

        // Optical Scope / Binoculars Mask & Reticle
        when {
            hud.binocularsActive -> BinocularsOverlay(hud)
            hud.isScoped && hud.currentWeapon.hasScope -> SniperScopeOverlay(hud)
            else -> DynamicCrosshair(hud)
        }

        // Top Tactical HUD (Health, Armor, Compass, Anya Comms, Pause)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Left: Health + Armor + Alert Status
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(TacticalObsidian.copy(alpha = 0.72f))
                        .border(1.dp, TacticalBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("HP", style = MaterialTheme.typography.labelSmall, color = PhosphorGreen, modifier = Modifier.width(24.dp))
                        LinearProgressIndicator(
                            progress = { (hud.hp / hud.maxHp).coerceIn(0f, 1f) },
                            color = if (hud.hp < 30f) KlaxonRed else PhosphorGreen,
                            trackColor = BunkerSlate,
                            modifier = Modifier.width(96.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("${hud.hp.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("AR", style = MaterialTheme.typography.labelSmall, color = ArmorCyan, modifier = Modifier.width(24.dp))
                        LinearProgressIndicator(
                            progress = { (hud.armor / hud.maxArmor).coerceIn(0f, 1f) },
                            color = ArmorCyan,
                            trackColor = BunkerSlate,
                            modifier = Modifier.width(96.dp).height(5.dp).clip(RoundedCornerShape(3.dp)),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("${hud.armor.toInt()}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }

                    // Stealth / Alarm pill
                    val (statusColor, statusText) = when {
                        hud.alarmActive -> KlaxonRed to "ALARM ACTIVE (${hud.alarmRemainingSec}s)"
                        hud.alertLevel == AlertLevel.COMBAT -> KlaxonRed to "HOSTILES ENGAGED"
                        hud.alertLevel == AlertLevel.SUSPICIOUS -> TacticalAmber to "ENEMY SUSPICIOUS"
                        else -> PhosphorGreen to "STEALTH: CLEAR"
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (hud.alarmActive || hud.alertLevel == AlertLevel.COMBAT) {
                                Icons.Default.Warning
                            } else {
                                Icons.Default.Security
                            },
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(13.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(statusText, style = MaterialTheme.typography.labelSmall, color = statusColor)
                    }
                }

                // Center: Compass Bearing & Current Objective
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                ) {
                    Surface(
                        color = TacticalObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                    ) {
                        Text(
                            text = "${compassCardinal(hud.playerYawDeg)}  ${hud.playerYawDeg.toInt().toString().padStart(3, '0')}°",
                            style = MaterialTheme.typography.labelMedium,
                            color = PhosphorGreen,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    val currentObj = hud.objectives.firstOrNull { it.isCurrent } ?: hud.objectives.lastOrNull()
                    if (currentObj != null) {
                        Spacer(Modifier.height(4.dp))
                        Surface(
                            color = TacticalObsidian.copy(alpha = 0.72f),
                            shape = RoundedCornerShape(6.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (currentObj.isExtraction) PhosphorGreen.copy(alpha = 0.7f) else TacticalAmber.copy(alpha = 0.6f),
                            ),
                        ) {
                            Text(
                                text = currentObj.title,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (currentObj.isExtraction) PhosphorGreen else TacticalAmber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            )
                        }
                    }
                }

                // Right: Live FPS readout + Pause button
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        color = TacticalObsidian.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                    ) {
                        val fpsColor = when {
                            hud.fps >= 50 -> PhosphorGreen
                            hud.fps >= 35 -> TacticalAmber
                            else -> KlaxonRed
                        }
                        Text(
                            text = "${hud.fps} FPS",
                            style = MaterialTheme.typography.labelSmall,
                            color = fpsColor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        )
                    }
                    Surface(
                        color = TacticalObsidian.copy(alpha = 0.78f),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                    ) {
                        IconButton(
                            onClick = onPauseClick,
                            modifier = Modifier.size(48.dp).testTag("pause_game_button"),
                        ) {
                            Icon(Icons.Default.Pause, contentDescription = "Pause game", tint = TextPrimary)
                        }
                    }
                }
            }

            // Anya Radio Comms Ticker
            AnimatedVisibility(
                visible = hud.anyaMessage.isNotBlank(),
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Surface(
                    color = BunkerSlate.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, PhosphorGreen.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Default.HeadsetMic,
                            contentDescription = "Anya radio comms",
                            tint = PhosphorGreen,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "ANYA: \"${hud.anyaMessage}\"",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DynamicCrosshair(hud: HudSnapshot) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val cx = size.width * 0.5f
        val cy = size.height * 0.5f
        val gap = if (hud.isCrouching) 9f else if (hud.isScoped) 6f else 15f
        val arm = 12f
        val chColor = if (hud.hitMarkerActive) {
            if (hud.headshotMarker) KlaxonRed else TacticalAmber
        } else {
            PhosphorGreen.copy(alpha = 0.88f)
        }
        drawLine(chColor, Offset(cx - gap - arm, cy), Offset(cx - gap, cy), 2.2f)
        drawLine(chColor, Offset(cx + gap, cy), Offset(cx + gap + arm, cy), 2.2f)
        drawLine(chColor, Offset(cx, cy - gap - arm), Offset(cx, cy - gap), 2.2f)
        drawLine(chColor, Offset(cx, cy + gap), Offset(cx, cy + gap + arm), 2.2f)
        drawCircle(chColor, radius = 2.2f, center = Offset(cx, cy))

        if (hud.hitMarkerActive) {
            val hmColor = if (hud.headshotMarker) KlaxonRed else Color.White
            val d1 = 7f
            val d2 = 16f
            drawLine(hmColor, Offset(cx - d2, cy - d2), Offset(cx - d1, cy - d1), 3f)
            drawLine(hmColor, Offset(cx + d2, cy - d2), Offset(cx + d1, cy - d1), 3f)
            drawLine(hmColor, Offset(cx - d2, cy + d2), Offset(cx - d1, cy + d1), 3f)
            drawLine(hmColor, Offset(cx + d2, cy + d2), Offset(cx + d1, cy + d1), 3f)
        }
    }
}

@Composable
private fun SniperScopeOverlay(hud: HudSnapshot) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = minOf(size.width, size.height) * 0.42f

            // Outer black vignette mask via thick stroke ring + dark frame
            val maskPath = Path().apply {
                addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                addOval(androidx.compose.ui.geometry.Rect(cx - r, cy - r, cx + r, cy + r))
                fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
            }
            drawPath(maskPath, Color.Black.copy(alpha = 0.94f))
            drawCircle(Color(0xFF1D2824), radius = r, center = Offset(cx, cy), style = Stroke(4f))

            // PSO-1 Russian Sniper Reticle
            val retColor = PhosphorGreen
            drawLine(retColor.copy(alpha = 0.7f), Offset(cx - r, cy), Offset(cx - 12f, cy), 1.8f)
            drawLine(retColor.copy(alpha = 0.7f), Offset(cx + 12f, cy), Offset(cx + r, cy), 1.8f)
            drawLine(retColor.copy(alpha = 0.7f), Offset(cx, cy + 12f), Offset(cx, cy + r), 1.8f)

            // Center aiming chevron
            drawLine(KlaxonRed, Offset(cx - 8f, cy + 8f), Offset(cx, cy), 2.5f)
            drawLine(KlaxonRed, Offset(cx + 8f, cy + 8f), Offset(cx, cy), 2.5f)

            // Windage mil-dots
            for (i in 1..4) {
                val dx = i * 24f
                drawLine(retColor, Offset(cx - dx, cy - 5f), Offset(cx - dx, cy + 5f), 1.5f)
                drawLine(retColor, Offset(cx + dx, cy - 5f), Offset(cx + dx, cy + 5f), 1.5f)
            }
        }
        Text(
            text = "PSO-1 OPTIC // ${hud.zoomLevel}X",
            style = MaterialTheme.typography.labelMedium,
            color = PhosphorGreen,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 170.dp),
        )
    }
}

@Composable
private fun BinocularsOverlay(hud: HudSnapshot) {
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val r = minOf(size.width, size.height) * 0.36f
            val offset = r * 0.55f

            val binoPath = Path().apply {
                addRect(androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height))
                addOval(androidx.compose.ui.geometry.Rect(cx - offset - r, cy - r, cx - offset + r, cy + r))
                addOval(androidx.compose.ui.geometry.Rect(cx + offset - r, cy - r, cx + offset + r, cy + r))
                fillType = androidx.compose.ui.graphics.PathFillType.EvenOdd
            }
            drawPath(binoPath, Color(0xFF04080A).copy(alpha = 0.92f))

            // Digital green rangefinder brackets
            drawLine(PhosphorGreen, Offset(cx - 34f, cy), Offset(cx - 12f, cy), 2f)
            drawLine(PhosphorGreen, Offset(cx + 12f, cy), Offset(cx + 34f, cy), 2f)
            drawLine(PhosphorGreen, Offset(cx, cy - 34f), Offset(cx, cy - 12f), 2f)
            drawLine(PhosphorGreen, Offset(cx, cy + 12f), Offset(cx, cy + 34f), 2f)
            drawCircle(PhosphorGreen.copy(alpha = 0.6f), radius = 48f, center = Offset(cx, cy), style = Stroke(1.5f))
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 135.dp),
        ) {
            val distText = hud.binocularsTargetDistance?.let { String.format("%.1f m", it) } ?: "---"
            Text(
                text = "BINOCULARS ${hud.zoomLevel}X  //  RANGE: $distText",
                style = MaterialTheme.typography.labelLarge,
                color = PhosphorGreen,
                fontWeight = FontWeight.Bold,
            )
            hud.binocularsTargetLabel?.let { lbl ->
                Spacer(Modifier.height(4.dp))
                Surface(
                    color = TacticalObsidian.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(4.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalAmber),
                ) {
                    Text(
                        text = "TARGET: $lbl",
                        style = MaterialTheme.typography.labelSmall,
                        color = TacticalAmber,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }
}

private fun compassCardinal(yawDeg: Float): String {
    val d = ((yawDeg % 360f) + 360f) % 360f
    return when {
        d < 22.5f || d >= 337.5f -> "N"
        d < 67.5f -> "NE"
        d < 112.5f -> "E"
        d < 157.5f -> "SE"
        d < 202.5f -> "S"
        d < 247.5f -> "SW"
        d < 292.5f -> "W"
        else -> "NW"
    }
}
