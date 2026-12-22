package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CupBracketDto
import com.example.data.model.CupMatchDto
import com.example.ui.components.ArenaBackgroundContainer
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
fun CupBracketScreen(
    bracket: CupBracketDto,
    onPlayMatch: (CupMatchDto) -> Unit,
    onAbandonCup: () -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val teamMap = bracket.teams.associateBy { it.id }
    val rounds = bracket.matches.groupBy { it.round }.toSortedMap()
    val nextPlayable = bracket.matches.firstOrNull { match ->
        match.winnerId == null &&
            match.teamAId != null && match.teamBId != null &&
            (teamMap[match.teamAId]?.isHuman == true || teamMap[match.teamBId]?.isHuman == true)
    }
    val humanEliminated = bracket.matches.any { m ->
        m.winnerId != null &&
            (teamMap[m.teamAId]?.isHuman == true || teamMap[m.teamBId]?.isHuman == true) &&
            m.winnerId != "team_human"
    }
    val championTeam = bracket.championId?.let { teamMap[it] }

    ArenaBackgroundContainer(glowIntensity = 0.6f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("${bracket.size}-TEAM CUP", style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                    Text(
                        text = "${bracket.difficultyName} Knockout Bracket",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldAccent,
                    )
                }
                IconButton(onClick = onAbandonCup) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Abandon cup", tint = DangerRed)
                }
            }

            if (championTeam != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = if (championTeam.isHuman) GoldAccent.copy(alpha = 0.16f) else ArenaSurfaceElevated,
                    border = BorderStroke(1.5.dp, if (championTeam.isHuman) GoldAccent else ArenaBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (championTeam.isHuman) "CUP CHAMPION!" else "TOURNAMENT COMPLETE",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            color = GoldAccent,
                        )
                        Text(
                            text = "${championTeam.name} lifted the trophy",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                        )
                    }
                }
            } else if (humanEliminated) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = DangerRed.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, DangerRed.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Eliminated from Cup", style = MaterialTheme.typography.titleMedium, color = DangerRed)
                        Text("Start a fresh knockout tournament from the Cup tab.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
            ) {
                rounds.forEach { (roundIdx, roundMatches) ->
                    item(key = "header_$roundIdx") {
                        val title = when {
                            bracket.size == 8 && roundIdx == 0 -> "QUARTER-FINALS"
                            (bracket.size == 8 && roundIdx == 1) || (bracket.size == 4 && roundIdx == 0) -> "SEMI-FINALS"
                            else -> "GRAND FINAL"
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (title == "GRAND FINAL") GoldAccent else EmeraldPrimary,
                            letterSpacing = 1.5.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                    items(roundMatches.sortedBy { it.slotIndex }, key = { it.id }) { m ->
                        val teamA = teamMap[m.teamAId]
                        val teamB = teamMap[m.teamBId]
                        val isHumanFixture = teamA?.isHuman == true || teamB?.isHuman == true

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = if (isHumanFixture && m.winnerId == null) ArenaSurfaceElevated else ArenaSurface,
                            border = BorderStroke(
                                width = if (isHumanFixture) 1.4.dp else 1.dp,
                                color = if (isHumanFixture) EmeraldPrimary.copy(alpha = 0.65f) else ArenaBorder,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                BracketTeamRow(
                                    name = teamA?.name ?: "TBD",
                                    score = m.scoreA,
                                    pen = m.penA,
                                    isHuman = teamA?.isHuman == true,
                                    isWinner = m.winnerId != null && m.winnerId == m.teamAId,
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(ArenaBorder)
                                )
                                BracketTeamRow(
                                    name = teamB?.name ?: "TBD",
                                    score = m.scoreB,
                                    pen = m.penB,
                                    isHuman = teamB?.isHuman == true,
                                    isWinner = m.winnerId != null && m.winnerId == m.teamBId,
                                )
                            }
                        }
                    }
                }
            }

            if (nextPlayable != null) {
                Button(
                    onClick = { onPlayMatch(nextPlayable) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .height(54.dp)
                        .testTag("cup_play_next_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Play ${nextPlayable.roundName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(
                    onClick = onAbandonCup,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ArenaSurfaceElevated, contentColor = TextPrimary),
                ) {
                    Text("Finish Tournament", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun BracketTeamRow(
    name: String,
    score: Int?,
    pen: Int?,
    isHuman: Boolean,
    isWinner: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (isHuman) "★ $name" else name,
            style = MaterialTheme.typography.titleSmall,
            color = when {
                isWinner -> EmeraldPrimary
                isHuman -> TextPrimary
                else -> TextSecondary
            },
            fontWeight = if (isWinner || isHuman) FontWeight.Bold else FontWeight.Normal,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (pen != null) {
                Text(
                    text = "($pen p)",
                    style = MaterialTheme.typography.labelSmall,
                    color = GoldAccent,
                )
            }
            Text(
                text = score?.toString() ?: "—",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = if (isWinner) EmeraldPrimary else TextPrimary,
            )
        }
    }
}
