package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.MissionConfig
import com.example.game.NodeType
import com.example.ui.theme.BunkerSlate
import com.example.ui.theme.BunkerSurface
import com.example.ui.theme.PhosphorGreen
import com.example.ui.theme.TacticalAmber
import com.example.ui.theme.TacticalBorder
import com.example.ui.theme.TacticalObsidian
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BriefingScreen(
    mission: MissionConfig,
    onDeploy: () -> Unit,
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
                .widthIn(max = 760.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(48.dp).testTag("briefing_back_button"),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to operations",
                        tint = TextPrimary,
                    )
                }
                Spacer(Modifier.width(6.dp))
                Column {
                    Text(
                        text = "MISSION BRIEFING // ${mission.codeName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = PhosphorGreen,
                    )
                    Text(
                        text = mission.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Anya Handler Comms Dossier Card
                Surface(
                    color = BunkerSlate,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, PhosphorGreen.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_anya_comms_1797022795264),
                            contentDescription = "Anya Intelligence Handler",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, PhosphorGreen.copy(alpha = 0.6f), RoundedCornerShape(8.dp)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "HANDLER: ANYA // LIVE SATELLITE LINK",
                                style = MaterialTheme.typography.labelSmall,
                                color = PhosphorGreen,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = mission.briefingText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                            )
                        }
                    }
                }

                // Primary Objectives
                Surface(
                    color = BunkerSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "PRIMARY OBJECTIVES",
                            style = MaterialTheme.typography.labelLarge,
                            color = TacticalAmber,
                        )
                        val objectives = mission.nodes
                            .filter { it.type == NodeType.OBJECTIVE_TERMINAL || it.type == NodeType.EXTRACTION_ZONE }
                            .sortedBy { if (it.type == NodeType.EXTRACTION_ZONE) 999 else it.objectiveOrder }
                        objectives.forEachIndexed { idx, node ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (node.type == NodeType.EXTRACTION_ZONE) PhosphorGreen else TacticalAmber,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "${idx + 1}. ${node.objectiveTitle ?: node.label}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }

                // Starting Armory Loadout
                Surface(
                    color = BunkerSurface,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, TacticalBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "ASSIGNED FIELD LOADOUT",
                            style = MaterialTheme.typography.labelLarge,
                            color = PhosphorGreen,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (w in mission.startingWeapons) {
                                Surface(
                                    color = BunkerSlate,
                                    shape = RoundedCornerShape(6.dp),
                                    border = BorderStroke(1.dp, TacticalBorder),
                                ) {
                                    Text(
                                        text = if (w.isSuppressed && !w.isMelee) "${w.displayName} (SILENCED)" else w.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                            Surface(
                                color = BunkerSlate,
                                shape = RoundedCornerShape(6.dp),
                                border = BorderStroke(1.dp, TacticalBorder),
                            ) {
                                Text(
                                    text = "Binoculars • Map Computer • 2x Medkit",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PhosphorGreen,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onDeploy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PhosphorGreen,
                    contentColor = TacticalObsidian,
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("deploy_mission_button"),
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("DEPLOY MISSION — I'M GOING IN", fontWeight = FontWeight.Bold)
            }
        }
    }
}
