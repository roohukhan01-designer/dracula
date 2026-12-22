package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Formation
import com.example.data.model.MatchSpeed
import com.example.data.model.PitchTheme
import com.example.data.model.UserSettings
import com.example.ui.components.ArenaSectionCard
import com.example.ui.components.RoohuEmblem
import com.example.ui.components.ScreenTitleHeader
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    settings: UserSettings,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onResetStats: () -> Unit,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ScreenTitleHeader(
                title = "SETTINGS",
                subtitle = "ARENA PREFERENCES & CREDITS",
            )
        }

        // Prominent Creator Credit Card
        item {
            ArenaSectionCard(borderColor = EmeraldPrimary.copy(alpha = 0.55f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    RoohuEmblem(size = 64.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = "CREATED BY ROOHU",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = EmeraldPrimary,
                            letterSpacing = 0.8.sp,
                        )
                        Text(
                            text = "Football Arena · Legends Edition",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextPrimary,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "roohukhan01@gmail.com",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }
        }

        // Team Names
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Club names", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    OutlinedTextField(
                        value = settings.playerOneName,
                        onValueChange = { name -> onUpdateSettings { it.copy(playerOneName = name) } },
                        label = { Text("Player 1 Club Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = settings.playerTwoName,
                        onValueChange = { name -> onUpdateSettings { it.copy(playerTwoName = name) } },
                        label = { Text("Player 2 Club Name (Pass & Play)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        // Match Preferences
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Match options", style = MaterialTheme.typography.titleMedium, color = TextPrimary)

                    // Duration
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("MATCH LENGTH", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            listOf(45 to "45s Blitz", 75 to "75s Pro", 110 to "110s Full").forEach { (sec, label) ->
                                SettingChoiceChip(
                                    label = label,
                                    selected = settings.matchDurationSec == sec,
                                    onClick = { onUpdateSettings { it.copy(matchDurationSec = sec) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Simulation speed
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("PITCH TEMPO", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            MatchSpeed.entries.forEach { spd ->
                                SettingChoiceChip(
                                    label = if (spd == MatchSpeed.NORMAL) "Normal (1x)" else "Turbo (1.6x)",
                                    selected = settings.matchSpeed == spd,
                                    onClick = { onUpdateSettings { it.copy(matchSpeed = spd) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Default formation
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("DEFAULT FORMATION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            Formation.entries.forEach { f ->
                                SettingChoiceChip(
                                    label = f.label,
                                    selected = settings.defaultFormation == f,
                                    onClick = { onUpdateSettings { it.copy(defaultFormation = f) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Pitch Theme
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("STADIUM TURF THEME", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            PitchTheme.entries.forEach { theme ->
                                SettingChoiceChip(
                                    label = theme.label.substringBefore(" "),
                                    selected = settings.pitchTheme == theme,
                                    onClick = { onUpdateSettings { it.copy(pitchTheme = theme) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show player names on pitch", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Text("Display tags under active & captain jerseys", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.showPlayerNames,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(showPlayerNames = v) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = EmeraldPrimary),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Haptic feedback", style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                            Text("Vibrate on goals, tackles, and shots", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Switch(
                            checked = settings.hapticsEnabled,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(hapticsEnabled = v) } },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = EmeraldPrimary),
                        )
                    }
                }
            }
        }

        // Reset Stats
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showResetDialog = true },
                shape = RoundedCornerShape(16.dp),
                color = DangerRed.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.45f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = DangerRed)
                    Column {
                        Text("Reset Hall of Fame & Career", style = MaterialTheme.typography.titleSmall, color = DangerRed)
                        Text("Clears match logs, scorers, achievements & active cup", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Football Arena v1.0 · Designed & Created by Roohu",
                style = MaterialTheme.typography.labelSmall,
                color = GoldAccent.copy(alpha = 0.8f),
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Reset all stats?", fontFamily = DisplayFontFamily, fontSize = 26.sp, color = TextPrimary) },
            text = { Text("All match records, top scorers, unlocked achievements, and any active cup bracket will be cleared.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        onResetStats()
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed, contentColor = Color.White),
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}

@Composable
private fun SettingChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) EmeraldPrimary.copy(alpha = 0.2f) else ArenaSurfaceElevated,
        border = BorderStroke(1.dp, if (selected) EmeraldPrimary else ArenaBorder),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) EmeraldPrimary else TextPrimary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                maxLines = 1,
            )
        }
    }
}
