package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import com.example.data.model.MatchResult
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
fun MatchSummaryScreen(
    result: MatchResult,
    cupBannerMessage: String?,
    onContinue: () -> Unit,
    onRematch: () -> Unit,
) {
    BackHandler(onBack = onContinue)

    val outcomeText = when {
        result.homeWon -> "VICTORY"
        result.isDraw -> "DRAW"
        else -> "FULL TIME"
    }
    val outcomeColor = when {
        result.homeWon -> EmeraldPrimary
        result.isDraw -> GoldAccent
        else -> DangerRed
    }

    ArenaBackgroundContainer(glowIntensity = 0.72f) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(Modifier.height(16.dp))

            Icon(
                imageVector = if (result.homeWon) Icons.Rounded.EmojiEvents else Icons.Rounded.SportsSoccer,
                contentDescription = null,
                tint = outcomeColor,
                modifier = Modifier.size(56.dp),
            )

            Text(
                text = outcomeText,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 48.sp,
                color = outcomeColor,
                letterSpacing = 1.sp,
            )

            if (cupBannerMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GoldAccent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, GoldAccent),
                ) {
                    Text(
                        text = cupBannerMessage,
                        style = MaterialTheme.typography.titleSmall,
                        color = GoldAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    )
                }
            }

            // Score Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = ArenaSurface,
                border = BorderStroke(1.dp, ArenaBorder),
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = result.homeTeamName,
                            style = MaterialTheme.typography.titleMedium,
                            color = EmeraldPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${result.homeScore}  —  ${result.awayScore}",
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 46.sp,
                            color = TextPrimary,
                        )
                        Text(
                            text = result.awayTeamName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextSecondary,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.End,
                        )
                    }
                    if (result.homePenScore != null && result.awayPenScore != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Penalties: ${result.homePenScore} - ${result.awayPenScore}",
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldAccent,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        SummaryMetric("POSSESSION", "${result.homePossession}%")
                        SummaryMetric("SHOTS", "${result.homeShots} - ${result.awayShots}")
                        SummaryMetric("MODE", result.mode.label)
                    }
                }
            }

            // Goals Timeline
            if (result.goals.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = ArenaSurface,
                    border = BorderStroke(1.dp, ArenaBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("SCORERS", style = MaterialTheme.typography.labelMedium, color = TextSecondary, letterSpacing = 1.4.sp)
                        result.goals.forEach { g ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "⚽  #${g.scorerNumber} ${g.scorerName}${if (g.assistName != null) " (${g.assistName})" else ""}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (g.isHome) EmeraldPrimary else TextSecondary,
                                )
                                Text(
                                    text = "${g.minute}'",
                                    fontFamily = DisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = TextPrimary,
                                )
                            }
                        }
                    }
                }
            }

            // Newly Unlocked Achievements
            if (result.newlyUnlockedAchievements.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = GoldAccent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("ACHIEVEMENTS UNLOCKED", style = MaterialTheme.typography.labelMedium, color = GoldAccent)
                        result.newlyUnlockedAchievements.forEach { ach ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(ach.badgeColorHex).copy(alpha = 0.25f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(ach.title, style = MaterialTheme.typography.labelLarge, color = Color(ach.badgeColorHex))
                                }
                                Text(ach.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("summary_continue_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = Color.Black),
            ) {
                Icon(Icons.Rounded.Home, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (result.cupMatchId != null) "Back to Cup Bracket" else "Continue to Arena",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }

            if (result.cupMatchId == null) {
                OutlinedButton(
                    onClick = onRematch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ArenaBorder),
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, tint = TextPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("Instant Rematch", color = TextPrimary, style = MaterialTheme.typography.titleSmall)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = TextPrimary,
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}
