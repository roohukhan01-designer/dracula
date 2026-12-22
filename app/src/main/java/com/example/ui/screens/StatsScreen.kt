package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArenaRepository
import com.example.data.local.MatchRecordEntity
import com.example.data.local.PlayerGoalStatEntity
import com.example.data.model.AchievementDef
import com.example.ui.components.ArenaSectionCard
import com.example.ui.components.ScreenTitleHeader
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StatsScreen(
    recentMatches: List<MatchRecordEntity>,
    topScorers: List<PlayerGoalStatEntity>,
    unlockedIds: Set<String>,
) {
    val wins = recentMatches.count { it.won }
    val losses = recentMatches.count { !it.won && !it.draw }
    val cups = if (AchievementDef.CUP_CHAMPION.id in unlockedIds) {
        maxOf(1, recentMatches.count { it.mode.contains("Cup") && it.won } / 2)
    } else 0
    val winRate = ArenaRepository.computeWinRate(wins, losses)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenTitleHeader(
                title = "HALL",
                subtitle = "OF FAME",
            )
        }

        // 4 KPI Counters Row matching video
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                KpiCounter("$wins", "Wins", EmeraldPrimary, Modifier.weight(1f))
                KpiCounter("$losses", "Losses", EmeraldPrimary, Modifier.weight(1f))
                KpiCounter("$cups", "Cups", EmeraldPrimary, Modifier.weight(1f))
                KpiCounter("$winRate%", "Win rate", EmeraldPrimary, Modifier.weight(1f))
            }
        }

        // Top Scorers Card
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Top scorers", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    if (topScorers.isEmpty()) {
                        Text(
                            text = "No goals logged yet. Play a match to put legends on the Hall of Fame leaderboard!",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                        )
                    } else {
                        topScorers.take(7).forEachIndexed { idx, s ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${idx + 1}. #${s.playerNumber} ${s.playerName}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (idx == 0) GoldAccent else TextPrimary,
                                    fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "${s.goals}",
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = TextPrimary,
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.SportsSoccer,
                                        contentDescription = "Goals",
                                        tint = TextPrimary.copy(alpha = 0.85f),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Achievements Card (2-column pills matching video)
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Achievements", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "${unlockedIds.size}/${AchievementDef.entries.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary,
                        )
                    }

                    AchievementDef.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            pair.forEach { ach ->
                                val unlocked = ach.id in unlockedIds
                                val tint = Color(ach.badgeColorHex)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (unlocked) tint.copy(alpha = 0.16f) else ArenaSurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (unlocked) tint.copy(alpha = 0.55f) else ArenaBorder,
                                    ),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                !unlocked -> Icons.Rounded.Lock
                                                ach == AchievementDef.CUP_CHAMPION -> Icons.Rounded.EmojiEvents
                                                ach == AchievementDef.WIN_STREAK_3 -> Icons.Rounded.LocalFireDepartment
                                                else -> Icons.Rounded.Star
                                            },
                                            contentDescription = null,
                                            tint = if (unlocked) tint else TextMuted,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = ach.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (unlocked) TextPrimary else TextMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recent Matches History
        if (recentMatches.isNotEmpty()) {
            item {
                ArenaSectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Recent matches", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        recentMatches.take(8).forEach { m ->
                            val badgeColor = when {
                                m.won -> EmeraldPrimary
                                m.draw -> GoldAccent
                                else -> DangerRed
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ArenaSurfaceElevated)
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${m.homeTeamName} vs ${m.awayTeamName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${m.mode} · ${m.difficulty}${m.topScorerName?.let { " · ★ $it" } ?: ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = badgeColor.copy(alpha = 0.2f),
                                ) {
                                    Text(
                                        text = "${m.homeScore}-${m.awayScore}${if (m.homePenScore != null) "p" else ""}",
                                        fontFamily = DisplayFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = badgeColor,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCounter(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 36.sp,
            color = color,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
        )
    }
}
