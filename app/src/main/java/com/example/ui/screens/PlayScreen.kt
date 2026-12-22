package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CupBracketDto
import com.example.data.model.Difficulty
import com.example.data.model.GameMode
import com.example.data.model.PassAndPlayStyle
import com.example.ui.components.ArenaSectionCard
import com.example.ui.components.DifficultyGrid
import com.example.ui.components.RoohuEmblem
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.SkyAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PlayScreen(
    activeCup: CupBracketDto?,
    onStartCpuDraft: (Difficulty) -> Unit,
    onStartPassAndPlay: (PassAndPlayStyle) -> Unit,
    onStartPenaltyDuel: (GameMode, Difficulty) -> Unit,
    onOpenSquadLab: () -> Unit,
    onResumeCup: () -> Unit,
) {
    var selectedPnpStyle by remember { mutableStateOf(PassAndPlayStyle.TACTICAL_DUEL) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 18.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Hero Header matching video aesthetic
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                RoohuEmblem(size = 98.dp)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "R  O  O  H  U",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    letterSpacing = 2.8.sp,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "FOOTBALL ARENA",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 44.sp,
                    lineHeight = 42.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.8.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Draft legends. Build your XI. Win the final.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                )
            }
        }

        // Resume active cup banner
        if (activeCup != null && activeCup.championId == null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onResumeCup)
                        .testTag("home_resume_cup_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = GoldAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.65f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(28.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ACTIVE ${activeCup.size}-TEAM CUP",
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Tap to resume your knockout run",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = GoldAccent)
                    }
                }
            }
        }

        // Card 1: Play vs CPU
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(EmeraldPrimary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.SmartToy, contentDescription = null, tint = EmeraldPrimary, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text("Play vs CPU", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Choose your rival's strength", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    DifficultyGrid(
                        onSelect = onStartCpuDraft,
                        testTagPrefix = "home_cpu",
                    )
                }
            }
        }

        // Card 2: Pass and play (Offline 2P Multiplayer)
        item {
            ArenaSectionCard(borderColor = SkyAccent.copy(alpha = 0.45f)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SkyAccent.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Groups, contentDescription = null, tint = SkyAccent, modifier = Modifier.size(25.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("Pass and play", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(EmeraldPrimary)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "OFFLINE 2P",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.Black,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                }
                            }
                            Text("Two players, one device — no internet needed", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }

                    // Mode switcher for offline 2P
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PassAndPlayStyle.entries.forEach { style ->
                            val selected = selectedPnpStyle == style
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { selectedPnpStyle = style },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) SkyAccent.copy(alpha = 0.18f) else ArenaSurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) SkyAccent else ArenaBorder),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) SkyAccent else TextSecondary,
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { onStartPassAndPlay(selectedPnpStyle) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("home_pass_and_play_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
                    ) {
                        Text("Start match-up", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Card 3: Penalty Shootout Duel
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GoldAccent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.SportsSoccer, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(24.dp))
                        }
                        Column {
                            Text("Penalty Duel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Aim corners & dive to save in sudden death", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onStartPenaltyDuel(GameMode.PENALTY_DUEL, Difficulty.NORMAL) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_penalty_cpu_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.6f)),
                        ) {
                            Text("vs CPU", color = GoldAccent, style = MaterialTheme.typography.labelLarge)
                        }
                        OutlinedButton(
                            onClick = { onStartPenaltyDuel(GameMode.PASS_AND_PLAY, Difficulty.NORMAL) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("home_penalty_pnp_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, SkyAccent.copy(alpha = 0.6f)),
                        ) {
                            Text("2P Shootout", color = SkyAccent, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Card 4: Dream XI Lab
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenSquadLab)
                    .testTag("home_squad_lab_card"),
                shape = RoundedCornerShape(20.dp),
                color = ArenaSurfaceElevated,
                border = BorderStroke(1.dp, ArenaBorder),
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(EmeraldPrimary.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EmeraldPrimary)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Dream XI Lab", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("Tactics, formation pitch & saved legend squads", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = TextSecondary)
                }
            }
        }

        // Subtle creator footer credit
        item {
            Text(
                text = "Crafted by Roohu",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}
