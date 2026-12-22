package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LegendsDatabase
import com.example.data.local.SavedSquadEntity
import com.example.data.model.Difficulty
import com.example.data.model.FootballPlayer
import com.example.data.model.Formation
import com.example.data.model.Squad
import com.example.ui.components.ArenaBackgroundContainer
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PitchEmeraldDark
import com.example.ui.theme.PitchEmeraldLight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SquadLabScreen(
    squad: Squad,
    savedSquads: List<SavedSquadEntity>,
    onFormationChange: (Formation) -> Unit,
    onReplacePlayer: (Int, FootballPlayer) -> Unit,
    onSetCaptain: (String) -> Unit,
    onSaveSquad: (String) -> Unit,
    onLoadSquad: (SavedSquadEntity) -> Unit,
    onDeleteSquad: (Int) -> Unit,
    onAutoFill: () -> Unit,
    onPlayWithSquad: (Squad, Difficulty) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedSlot by remember { mutableIntStateOf(-1) }
    var showSaveDialog by remember { mutableStateOf(false) }
    var squadNameInput by remember { mutableStateOf(squad.name) }

    ArenaBackgroundContainer(glowIntensity = 0.55f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("DREAM XI LAB", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text("Formation · Chemistry · Custom Squads", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                }
                IconButton(onClick = onAutoFill) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Auto optimize", tint = GoldAccent)
                }
                IconButton(onClick = { showSaveDialog = true }) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save squad", tint = EmeraldPrimary)
                }
            }

            // OVR & Chemistry Strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(squad.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("Tap any jersey to swap or make captain", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${squad.avgRating}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = GoldAccent)
                            Text("OVR", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${squad.chemistry}%", fontFamily = DisplayFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 26.sp, color = EmeraldPrimary)
                            Text("CHEM", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }

            // Formation Pills
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Formation.entries) { f ->
                    val sel = f == squad.formation
                    Surface(
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onFormationChange(f) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (sel) EmeraldPrimary else ArenaSurfaceElevated,
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                            Text(f.label, style = MaterialTheme.typography.labelLarge, color = if (sel) Color.Black else TextPrimary)
                        }
                    }
                }
            }

            // Visual Pitch Lineup Editor
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(PitchEmeraldDark)
                    .border(1.5.dp, ArenaBorder, RoundedCornerShape(20.dp)),
            ) {
                val widthDp = maxWidth
                val heightDp = maxHeight
                // Grass stripes
                Column(modifier = Modifier.fillMaxSize()) {
                    repeat(8) { i ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .background(if (i % 2 == 0) PitchEmeraldLight.copy(alpha = 0.7f) else PitchEmeraldDark)
                        )
                    }
                }
                // Halfway line
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(Color.White.copy(alpha = 0.35f))
                )

                val slots = squad.formation.homeSlots
                squad.starters.forEachIndexed { idx, p ->
                    val (sx, sy) = slots.getOrElse(idx) { 0.5f to 0.5f }
                    val xOff = widthDp * sx - 30.dp
                    val yOff = heightDp * (1f - sy) - 30.dp
                    val isCap = p.id == squad.captainId

                    Column(
                        modifier = Modifier
                            .offset(x = xOff, y = yOff)
                            .width(60.dp)
                            .clickable { selectedSlot = idx },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (idx == 0) GoldAccent else EmeraldPrimary)
                                .border(
                                    width = if (isCap) 2.5.dp else 1.5.dp,
                                    color = if (isCap) Color.White else Color.Black.copy(alpha = 0.6f),
                                    shape = CircleShape,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${p.number}",
                                fontFamily = DisplayFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Color.Black,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color.Black.copy(alpha = 0.72f),
                        ) {
                            Text(
                                text = "${if (isCap) "C·" else ""}${p.shortName}",
                                fontSize = 9.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }

            // Saved squads strip
            if (savedSquads.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(savedSquads, key = { it.id }) { s ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ArenaSurfaceElevated,
                            border = BorderStroke(1.dp, ArenaBorder),
                            modifier = Modifier.clickable { onLoadSquad(s) },
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(s.name, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                IconButton(onClick = { onDeleteSquad(s.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = DangerRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            // Play with Custom XI CTA
            Button(
                onClick = { onPlayWithSquad(squad, Difficulty.NORMAL) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Play Match with This XI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Slot Replacement Picker Dialog
    if (selectedSlot >= 0 && selectedSlot in squad.starters.indices) {
        val currentP = squad.starters[selectedSlot]
        val slotPos = squad.formation.slotPositions().getOrElse(selectedSlot) { currentP.position }
        val candidates = remember(slotPos) { LegendsDatabase.byPosition(slotPos) }

        AlertDialog(
            onDismissRequest = { selectedSlot = -1 },
            containerColor = ArenaSurface,
            title = {
                Text("Slot ${slotPos.code}: #${currentP.number} ${currentP.name}", fontFamily = DisplayFontFamily, fontSize = 24.sp, color = TextPrimary)
            },
            text = {
                Column(modifier = Modifier.height(340.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSetCaptain(currentP.id)
                            selectedSlot = -1
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, GoldAccent),
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Assign as Team Captain (+OVR Boost)", color = GoldAccent)
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(bottom = 8.dp),
                    ) {
                        items(candidates, key = { it.id }) { p ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onReplacePlayer(selectedSlot, p)
                                        selectedSlot = -1
                                    },
                                shape = RoundedCornerShape(10.dp),
                                color = if (p.id == currentP.id) EmeraldPrimary.copy(alpha = 0.2f) else ArenaSurfaceElevated,
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text("${p.flag} #${p.number} ${p.name}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("${p.rating}", fontFamily = DisplayFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = GoldAccent)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSlot = -1 }) {
                    Text("Close", color = TextSecondary)
                }
            },
        )
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = ArenaSurface,
            title = { Text("Save Dream XI", fontFamily = DisplayFontFamily, fontSize = 24.sp, color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = squadNameInput,
                    onValueChange = { squadNameInput = it },
                    label = { Text("Squad Name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveSquad(squadNameInput)
                        showSaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) { Text("Cancel", color = TextSecondary) }
            },
        )
    }
}
