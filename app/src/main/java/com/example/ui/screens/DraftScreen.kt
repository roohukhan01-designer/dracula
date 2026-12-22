package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FootballPlayer
import com.example.data.model.Formation
import com.example.data.model.GameMode
import com.example.ui.DraftState
import com.example.ui.components.ArenaBackgroundContainer
import com.example.ui.components.LegendPlayerCard
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DraftScreen(
    draftState: DraftState,
    onBack: () -> Unit,
    onFormationSelected: (Formation) -> Unit,
    onPickPlayer: (FootballPlayer) -> Unit,
    onAutoFill: () -> Unit,
    onLaunchMatch: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val turnColor = if (draftState.isPlayerOneTurn) EmeraldPrimary else SkyAccent
    val turnLabel = when {
        draftState.isComplete -> "SQUADS LOCKED"
        draftState.isPlayerOneTurn -> "${draftState.homeTeamName.uppercase()} PICKING"
        else -> "${draftState.awayTeamName.uppercase()} PICKING"
    }
    val homeAvg = if (draftState.homePicks.isEmpty()) 0 else draftState.homePicks.map { it.rating }.average().toInt()
    val awayAvg = if (draftState.awayPicks.isEmpty()) 0 else draftState.awayPicks.map { it.rating }.average().toInt()

    ArenaBackgroundContainer(glowIntensity = 0.55f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("draft_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (draftState.mode == GameMode.CUP_4 || draftState.mode == GameMode.CUP_8) {
                            "CUP DRAFT ROOM"
                        } else {
                            "LEGENDS DRAFT"
                        },
                        style = MaterialTheme.typography.headlineLarge,
                        color = TextPrimary,
                    )
                    Text(
                        text = "${draftState.mode.label} · ${draftState.difficulty.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                }
                if (!draftState.isComplete) {
                    OutlinedButton(
                        onClick = onAutoFill,
                        border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.6f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("draft_auto_button"),
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Auto XI", color = EmeraldPrimary, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Live comparison card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = ArenaSurface,
                border = BorderStroke(1.dp, turnColor.copy(alpha = 0.55f)),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = draftState.homeTeamName,
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldPrimary,
                            )
                            Text(
                                text = "${draftState.homePicks.size}/11 · $homeAvg OVR",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = TextPrimary,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = turnColor.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, turnColor.copy(alpha = 0.55f)),
                        ) {
                            Text(
                                text = turnLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = turnColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = draftState.awayTeamName,
                                style = MaterialTheme.typography.labelMedium,
                                color = SkyAccent,
                            )
                            Text(
                                text = "${draftState.awayPicks.size}/11 · $awayAvg OVR",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = TextPrimary,
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    val progress = (draftState.homePicks.size + draftState.awayPicks.size) / 22f
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = turnColor,
                        trackColor = ArenaSurfaceElevated,
                    )
                }
            }

            // Formation selector (before first pick)
            if (draftState.homePicks.isEmpty() && draftState.awayPicks.isEmpty()) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "FORMATION",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.4.sp,
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Formation.entries) { f ->
                        val selected = f == draftState.formation
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onFormationSelected(f) }
                                .testTag("draft_formation_${f.name}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) EmeraldPrimary else ArenaSurfaceElevated,
                            border = BorderStroke(1.dp, if (selected) EmeraldPrimary else ArenaBorder),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 18.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = f.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color.Black else TextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            AnimatedContent(
                targetState = draftState.isComplete,
                label = "draft_stage",
                modifier = Modifier.weight(1f),
            ) { complete ->
                if (!complete) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "ROUND ${draftState.pickRound + 1}/11 · SELECT ${draftState.currentNeededPosition.label.uppercase()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldAccent,
                                letterSpacing = 1.sp,
                            )
                            Text(
                                text = "Tap a card to draft",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 20.dp),
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            items(draftState.currentOptions, key = { it.id }) { player ->
                                LegendPlayerCard(
                                    player = player,
                                    onClick = { onPickPlayer(player) },
                                    badgeLabel = "DRAFT",
                                )
                            }
                        }
                    }
                } else {
                    // Both XIs Complete Summary
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldPrimary)
                            Text(
                                text = "STARTING XI READY — ${draftState.formation.label}",
                                style = MaterialTheme.typography.titleMedium,
                                color = EmeraldPrimary,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                        ) {
                            items(draftState.homePicks.indices.toList()) { idx ->
                                val hp = draftState.homePicks.getOrNull(idx)
                                val ap = draftState.awayPicks.getOrNull(idx)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    if (hp != null) DraftMiniRow(hp, EmeraldPrimary, Modifier.weight(1f))
                                    if (ap != null) DraftMiniRow(ap, SkyAccent, Modifier.weight(1f))
                                }
                            }
                        }
                        Button(
                            onClick = onLaunchMatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .height(54.dp)
                                .testTag("draft_kickoff_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (draftState.mode == GameMode.CUP_4 || draftState.mode == GameMode.CUP_8) {
                                    "Enter Knockout Bracket"
                                } else {
                                    "Kick Off Match"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftMiniRow(player: FootballPlayer, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = ArenaSurfaceElevated,
        border = BorderStroke(1.dp, ArenaBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${player.number}",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = accent,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.shortName,
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary,
                    maxLines = 1,
                )
                Text(
                    text = "${player.position.code} · ${player.rating} OVR",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }
        }
    }
}
