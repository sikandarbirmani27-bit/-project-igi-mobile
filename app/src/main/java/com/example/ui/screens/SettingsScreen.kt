package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.TacticalPreferences
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.BunkerSurface
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    preferences: TacticalPreferences,
    onSave: (Float, Boolean, Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TacticalObsidian),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 640.dp)
                .align(Alignment.Center)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("settings_back_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("FIELD CONFIGURATION", style = MaterialTheme.typography.labelMedium, color = PhosphorGreen)
                    Text("Tactical Settings", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
            }

            Surface(
                color = BunkerSurface,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, TacticalBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Touch Aim Sensitivity", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = String.format("%.1fx", preferences.aimSensitivity),
                                style = MaterialTheme.typography.labelLarge,
                                color = PhosphorGreen,
                            )
                        }
                        Slider(
                            value = preferences.aimSensitivity,
                            onValueChange = { onSave(it, preferences.aimAssistEnabled, preferences.soundEnabled) },
                            valueRange = 0.4f..2.2f,
                            colors = SliderDefaults.colors(
                                thumbColor = PhosphorGreen,
                                activeTrackColor = PhosphorGreen,
                                inactiveTrackColor = BunkerSlate,
                            ),
                            modifier = Modifier.testTag("sensitivity_slider"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mobile Aim Assist", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Subtle reticle magnetism near hostile targets",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        Switch(
                            checked = preferences.aimAssistEnabled,
                            onCheckedChange = { onSave(preferences.aimSensitivity, it, preferences.soundEnabled) },
                            colors = SwitchDefaults.colors(checkedThumbColor = TacticalObsidian, checkedTrackColor = PhosphorGreen),
                            modifier = Modifier.testTag("aim_assist_switch"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tactical Audio Effects", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                "Gunshots, footsteps, klaxon alarms, and terminal chimes",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                            )
                        }
                        Switch(
                            checked = preferences.soundEnabled,
                            onCheckedChange = { onSave(preferences.aimSensitivity, preferences.aimAssistEnabled, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = TacticalObsidian, checkedTrackColor = PhosphorGreen),
                            modifier = Modifier.testTag("sound_switch"),
                        )
                    }
                }
            }
        }
    }
}
