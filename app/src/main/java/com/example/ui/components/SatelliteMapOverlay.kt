package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SatelliteAlt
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.EnemyAiState
import com.example.game.HudSnapshot
import com.example.game.MissionConfig
import com.example.game.NodeType
import com.example.ui.theme.ArmorCyan
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.BunkerSurface
import com.example.ui.theme.KlaxonRed
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SatelliteMapOverlay(
    mission: MissionConfig,
    hud: HudSnapshot,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalObsidian.copy(alpha = 0.92f))
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(12.dp),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = BunkerSlate,
            shape = RoundedCornerShape(10.dp),
            border = androidx.compose.foundation.BorderStroke(1.5.dp, PhosphorGreen.copy(alpha = 0.65f)),
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SatelliteAlt,
                            contentDescription = "Satellite uplink",
                            tint = PhosphorGreen,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "IGI SATELLITE MAP COMPUTER",
                                style = MaterialTheme.typography.titleMedium,
                                color = PhosphorGreen,
                            )
                            Text(
                                text = "${mission.codeName} // ${mission.location}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_map_button"),
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close tactical map", tint = TextPrimary)
                    }
                }

                Spacer(Modifier.height(10.dp))

                BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    val isWide = maxWidth > 560.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SatelliteRadarCanvas(
                                mission = mission,
                                hud = hud,
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(1f),
                            )
                            MapIntelSidebar(
                                hud = hud,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SatelliteRadarCanvas(
                                mission = mission,
                                hud = hud,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                            )
                            MapIntelSidebar(
                                hud = hud,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhosphorGreen,
                        contentColor = TacticalObsidian,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("resume_from_map_button"),
                ) {
                    Text("RETURN TO FIELD", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SatelliteRadarCanvas(
    mission: MissionConfig,
    hud: HudSnapshot,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF06110B))
            .border(1.dp, PhosphorGreen.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val mapSpan = mission.mapHalfExtent * 2f
            val side = minOf(size.width, size.height)
            val offsetX = (size.width - side) * 0.5f
            val offsetY = (size.height - side) * 0.5f

            fun toScreen(wx: Float, wz: Float): Offset {
                val nx = (wx + mission.mapHalfExtent) / mapSpan
                val nz = (wz + mission.mapHalfExtent) / mapSpan
                return Offset(offsetX + nx * side, offsetY + nz * side)
            }

            fun scaleLen(meters: Float): Float = (meters / mapSpan) * side

            // Radar grid lines
            val gridSteps = 8
            for (i in 0..gridSteps) {
                val frac = i.toFloat() / gridSteps
                val gx = offsetX + frac * side
                val gy = offsetY + frac * side
                drawLine(PhosphorGreen.copy(alpha = 0.14f), Offset(gx, offsetY), Offset(gx, offsetY + side), 1f)
                drawLine(PhosphorGreen.copy(alpha = 0.14f), Offset(offsetX, gy), Offset(offsetX + side, gy), 1f)
            }

            // World buildings & cover wireframe
            for (b in mission.boxes) {
                if (!b.blocksMovement && b.sizeY < 0.2f) continue
                val tl = toScreen(b.minX, b.minZ)
                val w = scaleLen(b.sizeX).coerceAtLeast(2f)
                val h = scaleLen(b.sizeZ).coerceAtLeast(2f)
                drawRect(
                    color = PhosphorGreen.copy(alpha = 0.14f),
                    topLeft = tl,
                    size = Size(w, h),
                )
                drawRect(
                    color = PhosphorGreen.copy(alpha = 0.50f),
                    topLeft = tl,
                    size = Size(w, h),
                    style = Stroke(width = 1.4f),
                )
            }

            // Interactive Nodes (Objectives, Alarm Boxes, Supplies, Helipad)
            for (n in hud.radarNodes) {
                val p = toScreen(n.x, n.z)
                when (n.type) {
                    NodeType.OBJECTIVE_TERMINAL -> {
                        val c = if (n.completed) Color.Gray else TacticalAmber
                        drawCircle(c.copy(alpha = 0.25f), radius = 12f, center = p)
                        drawCircle(c, radius = 5.5f, center = p)
                    }
                    NodeType.ALARM_BOX -> {
                        if (!n.completed) {
                            drawRect(KlaxonRed, topLeft = Offset(p.x - 4.5f, p.y - 4.5f), size = Size(9f, 9f))
                        }
                    }
                    NodeType.EXTRACTION_ZONE -> {
                        drawCircle(PhosphorGreen, radius = 11f, center = p, style = Stroke(2.2f))
                        drawCircle(PhosphorGreen.copy(alpha = 0.3f), radius = 7f, center = p)
                    }
                    NodeType.MEDKIT_CRATE -> if (!n.completed) drawCircle(Color.White, radius = 3.5f, center = p)
                    NodeType.AMMO_CRATE -> if (!n.completed) drawCircle(TacticalAmber.copy(alpha = 0.8f), radius = 3.5f, center = p)
                    NodeType.ARMOR_VEST -> if (!n.completed) drawCircle(ArmorCyan, radius = 3.5f, center = p)
                }
            }

            // Security Cameras & vision wedges
            for (cam in hud.radarCameras) {
                val p = toScreen(cam.x, cam.z)
                if (cam.isActive) {
                    val rad = Math.toRadians(cam.yawDeg.toDouble())
                    val tip = Offset(
                        p.x + sin(rad).toFloat() * scaleLen(11f),
                        p.y - cos(rad).toFloat() * scaleLen(11f),
                    )
                    drawLine(ArmorCyan.copy(alpha = 0.65f), p, tip, strokeWidth = 2.2f)
                }
                drawCircle(if (cam.isActive) ArmorCyan else Color.Gray, radius = 4f, center = p)
            }

            // Live Enemy Blips + look vector
            for (e in hud.radarEnemies) {
                val p = toScreen(e.x, e.z)
                val color = when (e.state) {
                    EnemyAiState.COMBAT -> KlaxonRed
                    EnemyAiState.SUSPICIOUS -> TacticalAmber
                    EnemyAiState.PATROL -> Color(0xFFFF6E6E)
                    EnemyAiState.DEAD -> Color.Gray
                }
                val rad = Math.toRadians(e.yawDeg.toDouble())
                val look = Offset(p.x + sin(rad).toFloat() * 11f, p.y - cos(rad).toFloat() * 11f)
                drawLine(color.copy(alpha = 0.85f), p, look, strokeWidth = 2f)
                drawCircle(color, radius = 5f, center = p)
            }

            // Player Position & Directional Arrow
            val pp = toScreen(hud.playerX, hud.playerZ)
            val pRad = Math.toRadians(hud.playerYawDeg.toDouble())
            val fx = sin(pRad).toFloat()
            val fy = -cos(pRad).toFloat()
            val rx = cos(pRad).toFloat()
            val ry = sin(pRad).toFloat()

            // FOV lines
            val fovLen = scaleLen(14f)
            val leftRad = Math.toRadians((hud.playerYawDeg - 32f).toDouble())
            val rightRad = Math.toRadians((hud.playerYawDeg + 32f).toDouble())
            drawLine(
                PhosphorGreen.copy(alpha = 0.4f),
                pp,
                Offset(pp.x + sin(leftRad).toFloat() * fovLen, pp.y - cos(leftRad).toFloat() * fovLen),
                1.5f,
            )
            drawLine(
                PhosphorGreen.copy(alpha = 0.4f),
                pp,
                Offset(pp.x + sin(rightRad).toFloat() * fovLen, pp.y - cos(rightRad).toFloat() * fovLen),
                1.5f,
            )

            val arrow = Path().apply {
                moveTo(pp.x + fx * 11f, pp.y + fy * 11f)
                lineTo(pp.x - fx * 6f + rx * 6f, pp.y - fy * 6f + ry * 6f)
                lineTo(pp.x - fx * 6f - rx * 6f, pp.y - fy * 6f - ry * 6f)
                close()
            }
            drawPath(arrow, color = PhosphorGreen)
        }

        Text(
            text = "NORTH ▲",
            style = MaterialTheme.typography.labelSmall,
            color = PhosphorGreen.copy(alpha = 0.85f),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 6.dp),
        )
    }
}

@Composable
private fun MapIntelSidebar(
    hud: HudSnapshot,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BunkerSurface)
            .border(1.dp, TacticalBorder, RoundedCornerShape(8.dp))
            .padding(10.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "MISSION OBJECTIVES",
            style = MaterialTheme.typography.labelLarge,
            color = TacticalAmber,
        )
        for (obj in hud.objectives) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (obj.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = when {
                        obj.completed -> PhosphorGreen
                        obj.isCurrent -> TacticalAmber
                        else -> TextSecondary
                    },
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = obj.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (obj.completed) TextSecondary else TextPrimary,
                )
            }
        }

        Spacer(Modifier.height(4.dp))
        Text(
            text = "RADAR LEGEND",
            style = MaterialTheme.typography.labelLarge,
            color = PhosphorGreen,
        )
        LegendRow(PhosphorGreen, "David Jones (You) / Extraction")
        LegendRow(KlaxonRed, "Hostile Guard / Alarm Junction")
        LegendRow(TacticalAmber, "Primary Objective Terminal")
        LegendRow(ArmorCyan, "Surveillance Camera / Kevlar")
    }
}

@Composable
private fun LegendRow(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, RoundedCornerShape(2.dp)),
        )
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
