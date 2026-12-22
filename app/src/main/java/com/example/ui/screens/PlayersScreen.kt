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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import androidx.compose.ui.unit.dp
import com.example.data.LegendsDatabase
import com.example.data.local.PlayerGoalStatEntity
import com.example.data.model.FootballPlayer
import com.example.data.model.Position
import com.example.ui.components.LegendPlayerCard
import com.example.ui.components.PlayerDetailSheet
import com.example.ui.components.ScreenTitleHeader
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.ArenaSurface
import com.example.ui.theme.ArenaSurfaceElevated
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun PlayersScreen(
    playerStats: List<PlayerGoalStatEntity>,
) {
    var selectedFilter by remember { mutableStateOf<Position?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedPlayer by remember { mutableStateOf<FootballPlayer?>(null) }

    val statsMap = remember(playerStats) { playerStats.associateBy { it.playerId } }

    val filteredPlayers by remember(selectedFilter, searchQuery) {
        derivedStateOf {
            LegendsDatabase.allPlayers.filter { p ->
                val posMatch = selectedFilter == null || p.position == selectedFilter
                val q = searchQuery.trim().lowercase()
                val textMatch = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.fullName.lowercase().contains(q) ||
                    p.country.lowercase().contains(q) ||
                    p.countryCode.lowercase().contains(q) ||
                    "#${p.number}".contains(q)
                posMatch && textMatch
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .padding(top = 20.dp),
    ) {
        ScreenTitleHeader(
            title = "PLAYER",
            subtitle = "DATABASE · ${LegendsDatabase.totalCount} LEGENDS",
            subtitleColor = EmeraldPrimary,
        )

        // Position Filter Pills
        val filterItems: List<Pair<String, Position?>> = listOf(
            "ALL" to null,
            "GK" to Position.GK,
            "DF" to Position.DF,
            "MF" to Position.MF,
            "FW" to Position.FW,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(filterItems) { (label, pos) ->
                val active = selectedFilter == pos
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { selectedFilter = pos }
                        .testTag("players_filter_$label"),
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) EmeraldPrimary else ArenaSurfaceElevated,
                    border = BorderStroke(1.dp, if (active) EmeraldPrimary else ArenaBorder),
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.Black else TextPrimary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search name, #number or country...", color = TextMuted) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextMuted) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = ArenaSurface,
                unfocusedContainerColor = ArenaSurface,
                focusedBorderColor = EmeraldPrimary,
                unfocusedBorderColor = ArenaBorder,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("players_search_input"),
        )

        Spacer(Modifier.height(12.dp))

        if (filteredPlayers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text("No legends matched \"$searchQuery\"", color = TextSecondary)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(filteredPlayers, key = { it.id }) { player ->
                    LegendPlayerCard(
                        player = player,
                        compact = true,
                        onClick = { inspectedPlayer = player },
                    )
                }
            }
        }
    }

    inspectedPlayer?.let { p ->
        val stat = statsMap[p.id]
        PlayerDetailSheet(
            player = p,
            careerGoals = stat?.goals ?: 0,
            careerMatches = stat?.matches ?: 0,
            onDismiss = { inspectedPlayer = null },
        )
    }
}
