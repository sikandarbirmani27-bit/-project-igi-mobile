package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.GameEngine
import com.example.game.HudSnapshot
import com.example.game.WeaponType
import com.example.ui.theme.ArmorCyan
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.KlaxonRed
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.hypot

@Composable
fun TouchControlsLayer(
    hud: HudSnapshot,
    engine: GameEngine,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        // Right-half (and upper-center) drag-to-aim surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        engine.applyLookDelta(dragAmount.x, dragAmount.y)
                    }
                },
        )

        // Bottom ergonomic control deck (safe above nav bar)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            // Contextual Interact Button (Center-Bottom above weapon strip)
            if (hud.nearbyPrompt != null) {
                Button(
                    onClick = { engine.interact() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PhosphorGreen,
                        contentColor = TacticalObsidian,
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 112.dp)
                        .height(48.dp)
                        .testTag("interact_button"),
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(hud.nearbyPrompt, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
            }

            // Left Thumb Controls: Map / Bino / Medkit / Crouch + Virtual Joystick
            Column(
                modifier = Modifier.align(Alignment.BottomStart),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TacticalCircleButton(
                        icon = Icons.Default.Map,
                        label = "MAP",
                        active = false,
                        tint = PhosphorGreen,
                        testTag = "map_computer_button",
                        onClick = onOpenMap,
                    )
                    TacticalCircleButton(
                        icon = Icons.Default.Visibility,
                        label = "BINO",
                        active = hud.binocularsActive,
                        tint = ArmorCyan,
                        testTag = "binoculars_button",
                        onClick = { engine.toggleBinoculars() },
                    )
                    TacticalCircleButton(
                        icon = Icons.Default.MedicalServices,
                        label = "MED ${hud.medkits}",
                        active = false,
                        tint = if (hud.medkits > 0) KlaxonRed else TextSecondary,
                        testTag = "medkit_button",
                        onClick = { engine.useMedkit() },
                    )
                }

                VirtualMovementJoystick(
                    onMove = { mx, my ->
                        engine.moveInputX = mx
                        engine.moveInputY = my
                    },
                    modifier = Modifier.testTag("movement_joystick"),
                )
            }

            // Right Thumb Controls: Crouch / Jump / Reload / Scope + Hold-to-Fire & Aim button
            Column(
                modifier = Modifier.align(Alignment.BottomEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TacticalCircleButton(
                        icon = Icons.Default.Compress,
                        label = if (hud.isCrouching) "LOW" else "DUCK",
                        active = hud.isCrouching,
                        tint = TacticalAmber,
                        testTag = "crouch_button",
                        onClick = { engine.toggleCrouch() },
                    )
                    TacticalCircleButton(
                        icon = Icons.Default.ArrowUpward,
                        label = "JUMP",
                        active = false,
                        tint = TextPrimary,
                        testTag = "jump_button",
                        onClick = { engine.jump() },
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        TacticalCircleButton(
                            icon = Icons.Default.CenterFocusStrong,
                            label = if (hud.binocularsActive || hud.isScoped) "${hud.zoomLevel}X" else "AIM",
                            active = hud.isScoped || hud.binocularsActive,
                            tint = PhosphorGreen,
                            testTag = "scope_aim_button",
                            onClick = { engine.toggleScopeOrZoom() },
                        )
                        TacticalCircleButton(
                            icon = Icons.Default.Refresh,
                            label = "RLD",
                            active = hud.isReloading,
                            tint = TacticalAmber,
                            testTag = "reload_button",
                            onClick = { engine.startReload() },
                        )
                    }

                    // Primary Fire Button (Tap or Hold + Drag to track target)
                    FireActionPad(
                        isKnife = hud.currentWeapon == WeaponType.KNIFE,
                        onPressStart = {
                            engine.isFiringHeld = true
                            engine.triggerSingleFire()
                        },
                        onDragLook = { dx, dy -> engine.applyLookDelta(dx, dy) },
                        onPressEnd = { engine.isFiringHeld = false },
                        modifier = Modifier.testTag("fire_button"),
                    )
                }
            }

            // Bottom-Center Weapon Selector & Ammo Readout
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Reload progress or Ammo readout
                Surface(
                    color = TacticalObsidian.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TacticalBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val ammoStr = if (hud.currentWeapon.isMelee) {
                            "${hud.currentWeapon.shortName}  //  SILENT"
                        } else {
                            "${hud.currentWeapon.shortName}  ${hud.ammoInMag} / ${hud.reserveAmmo}"
                        }
                        Text(
                            text = ammoStr,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (!hud.currentWeapon.isMelee && hud.ammoInMag <= 4) KlaxonRed else TextPrimary,
                        )
                        if (hud.isReloading) {
                            Spacer(Modifier.height(3.dp))
                            LinearProgressIndicator(
                                progress = { hud.reloadProgress },
                                color = TacticalAmber,
                                trackColor = BunkerSlate,
                                modifier = Modifier.width(100.dp).height(4.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    for (slot in hud.weaponSlots) {
                        val bg = if (slot.selected) PhosphorGreen.copy(alpha = 0.25f) else TacticalObsidian.copy(alpha = 0.72f)
                        val borderCol = if (slot.selected) PhosphorGreen else TacticalBorder
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(bg)
                                .border(1.dp, borderCol, RoundedCornerShape(5.dp))
                                .clickable { engine.selectWeapon(slot.weapon) }
                                .padding(horizontal = 7.dp, vertical = 8.dp)
                                .testTag("weapon_slot_${slot.weapon.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = slot.weapon.shortName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (slot.selected) PhosphorGreen else TextSecondary,
                                fontWeight = if (slot.selected) FontWeight.Bold else FontWeight.Normal,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualMovementJoystick(
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val outerRadiusDp = 58.dp

    Box(
        modifier = modifier
            .size(outerRadiusDp * 2)
            .clip(CircleShape)
            .background(TacticalObsidian.copy(alpha = 0.45f))
            .border(1.5.dp, PhosphorGreen.copy(alpha = 0.45f), CircleShape)
            .pointerInput(Unit) {
                val maxDist = size.width * 0.40f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val center = Offset(size.width * 0.5f, size.height * 0.5f)
                    fun updateFromPos(pos: Offset) {
                        val dx = pos.x - center.x
                        val dy = pos.y - center.y
                        val dist = hypot(dx, dy)
                        val clamped = if (dist > maxDist && dist > 0.001f) {
                            Offset(dx / dist * maxDist, dy / dist * maxDist)
                        } else {
                            Offset(dx, dy)
                        }
                        knobOffset = clamped
                        onMove(clamped.x / maxDist, -clamped.y / maxDist)
                    }
                    updateFromPos(down.position)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        updateFromPos(change.position)
                    }
                    knobOffset = Offset.Zero
                    onMove(0f, 0f)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(size.width * 0.5f, size.height * 0.5f)
            drawCircle(PhosphorGreen.copy(alpha = 0.16f), radius = size.minDimension * 0.34f, center = c, style = Stroke(1.5f))
            val knobPos = c + knobOffset
            drawCircle(PhosphorGreen.copy(alpha = 0.40f), radius = 26.dp.toPx(), center = knobPos)
            drawCircle(PhosphorGreen, radius = 26.dp.toPx(), center = knobPos, style = Stroke(2f))
        }
    }
}

@Composable
private fun FireActionPad(
    isKnife: Boolean,
    onPressStart: () -> Unit,
    onDragLook: (Float, Float) -> Unit,
    onPressEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pressed by remember { mutableStateOf(false) }
    val fill = if (pressed) KlaxonRed.copy(alpha = 0.72f) else KlaxonRed.copy(alpha = 0.38f)

    Box(
        modifier = modifier
            .size(82.dp)
            .clip(CircleShape)
            .background(fill)
            .border(2.dp, KlaxonRed, CircleShape)
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    pressed = true
                    onPressStart()
                    var prevPos = down.position
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        val delta = change.position - prevPos
                        prevPos = change.position
                        if (delta != Offset.Zero) {
                            onDragLook(delta.x, delta.y)
                        }
                        change.consume()
                    }
                    pressed = false
                    onPressEnd()
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Default.GpsFixed,
                contentDescription = if (isKnife) "Melee slash" else "Fire weapon",
                tint = Color.White,
                modifier = Modifier.size(30.dp),
            )
            Text(
                text = if (isKnife) "SLASH" else "FIRE",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun TacticalCircleButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        color = if (active) tint.copy(alpha = 0.28f) else TacticalObsidian.copy(alpha = 0.72f),
        shape = CircleShape,
        border = androidx.compose.foundation.BorderStroke(1.2.dp, if (active) tint else TacticalBorder),
        modifier = Modifier.size(48.dp).testTag(testTag),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
        }
    }
}
