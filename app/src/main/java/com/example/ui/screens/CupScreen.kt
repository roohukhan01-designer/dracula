package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CupBracketDto
import com.example.data.model.Difficulty
import com.example.ui.components.ArenaSectionCard
import com.example.ui.components.DifficultyGrid
import com.example.ui.components.ScreenTitleHeader
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CupScreen(
    activeCup: CupBracketDto?,
    onStartCup: (size: Int, difficulty: Difficulty) -> Unit,
    onResumeCup: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            ScreenTitleHeader(
                title = "FULL CUP",
                subtitle = "KNOCKOUT TOURNAMENT",
            )
        }

        if (activeCup != null && activeCup.championId == null) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .clickable(onClick = onResumeCup)
                        .testTag("cup_resume_card"),
                    shape = RoundedCornerShape(18.dp),
                    color = GoldAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.2.dp, GoldAccent),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(30.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Resume ${activeCup.size}-team cup (${activeCup.difficultyName})",
                                style = MaterialTheme.typography.titleSmall,
                                color = GoldAccent,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("Continue your active knockout bracket", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = GoldAccent)
                    }
                }
            }
        }

        // 4-team cup
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(32.dp))
                        Column {
                            Text("4-team cup", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Semi-finals and final", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    DifficultyGrid(
                        onSelect = { onStartCup(4, it) },
                        testTagPrefix = "cup4",
                    )
                }
            }
        }

        // 8-team cup
        item {
            ArenaSectionCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(32.dp))
                        Column {
                            Text("8-team cup", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("Quarter-finals, semi-finals, final", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    DifficultyGrid(
                        onSelect = { onStartCup(8, it) },
                        testTagPrefix = "cup8",
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "You draft against a rival in round one. The other teams are built by the CPU. Draws go straight to a live penalty shootout.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
            )
        }
    }
}
