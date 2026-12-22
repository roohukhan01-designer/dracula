package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.GameMode
import com.example.data.model.MainTab
import com.example.ui.AppScreen
import com.example.ui.ArenaViewModel
import com.example.ui.components.ArenaBackgroundContainer
import com.example.ui.screens.CupBracketScreen
import com.example.ui.screens.CupScreen
import com.example.ui.screens.DraftScreen
import com.example.ui.screens.LiveMatchScreen
import com.example.ui.screens.MatchSummaryScreen
import com.example.ui.screens.PenaltyShootoutScreen
import com.example.ui.screens.PlayScreen
import com.example.ui.screens.PlayersScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SquadLabScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.TacticalDuelScreen
import com.example.ui.theme.ArenaBackground
import com.example.ui.theme.ArenaBorder
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.FootballArenaTheme
import com.example.ui.theme.TextMuted

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FootballArenaTheme {
                FootballArenaApp()
            }
        }
    }
}

@Composable
fun FootballArenaApp(vm: ArenaViewModel = viewModel()) {
    val selectedTab by vm.selectedTab.collectAsStateWithLifecycle()
    val currentScreen by vm.currentScreen.collectAsStateWithLifecycle()
    val draftState by vm.draftState.collectAsStateWithLifecycle()
    val activeMatch by vm.activeMatch.collectAsStateWithLifecycle()
    val lastResult by vm.lastResult.collectAsStateWithLifecycle()
    val cupWinnerMessage by vm.pendingCupWinnerMessage.collectAsStateWithLifecycle()
    val settings by vm.settings.collectAsStateWithLifecycle()
    val recentMatches by vm.recentMatches.collectAsStateWithLifecycle()
    val topScorers by vm.topScorers.collectAsStateWithLifecycle()
    val allPlayerStats by vm.allPlayerStats.collectAsStateWithLifecycle()
    val unlockedIds by vm.unlockedAchievementIds.collectAsStateWithLifecycle()
    val activeCup by vm.activeCup.collectAsStateWithLifecycle()
    val savedSquads by vm.savedSquads.collectAsStateWithLifecycle()
    val labSquad by vm.labSquad.collectAsStateWithLifecycle()

    when (currentScreen) {
        AppScreen.Home -> {
            ArenaBackgroundContainer {
                Scaffold(
                    containerColor = Color.Transparent,
                    bottomBar = {
                        ArenaBottomBar(
                            selected = selectedTab,
                            onSelect = vm::selectTab,
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (selectedTab) {
                            MainTab.PLAY -> PlayScreen(
                                activeCup = activeCup,
                                onStartCpuDraft = { diff -> vm.startDraft(GameMode.VS_CPU, diff) },
                                onStartPassAndPlay = { style ->
                                    vm.startDraft(
                                        mode = GameMode.PASS_AND_PLAY,
                                        difficulty = com.example.data.model.Difficulty.NORMAL,
                                        passAndPlayStyle = style,
                                    )
                                },
                                onStartPenaltyDuel = { mode, diff -> vm.startStandalonePenaltyDuel(mode, diff) },
                                onOpenSquadLab = vm::openSquadLab,
                                onResumeCup = vm::openActiveCup,
                            )

                            MainTab.CUP -> CupScreen(
                                activeCup = activeCup,
                                onStartCup = { size, diff ->
                                    vm.startDraft(
                                        mode = if (size == 4) GameMode.CUP_4 else GameMode.CUP_8,
                                        difficulty = diff,
                                        cupSize = size,
                                    )
                                },
                                onResumeCup = vm::openActiveCup,
                            )

                            MainTab.PLAYERS -> PlayersScreen(playerStats = allPlayerStats)

                            MainTab.STATS -> StatsScreen(
                                recentMatches = recentMatches,
                                topScorers = topScorers,
                                unlockedIds = unlockedIds,
                            )

                            MainTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onUpdateSettings = vm.repository::updateSettings,
                                onResetStats = vm::resetAllStats,
                            )
                        }
                    }
                }
            }
        }

        AppScreen.Draft -> DraftScreen(
            draftState = draftState,
            onBack = vm::navigateBackToHome,
            onFormationSelected = vm::changeDraftFormation,
            onPickPlayer = vm::makeDraftPick,
            onAutoFill = vm::autoCompleteDraft,
            onLaunchMatch = vm::launchMatchFromDraft,
        )

        AppScreen.LiveMatch -> activeMatch?.let { cfg ->
            LiveMatchScreen(
                config = cfg,
                settings = settings,
                onMatchFinished = vm::onLiveMatchFinished,
                onExitMatch = vm::navigateBackToHome,
            )
        }

        AppScreen.TacticalDuel -> activeMatch?.let { cfg ->
            TacticalDuelScreen(
                config = cfg,
                hapticsEnabled = settings.hapticsEnabled,
                onMatchFinished = vm::onLiveMatchFinished,
                onBack = vm::navigateBackToHome,
            )
        }

        AppScreen.PenaltyShootout -> activeMatch?.let { cfg ->
            PenaltyShootoutScreen(
                config = cfg,
                hapticsEnabled = settings.hapticsEnabled,
                onShootoutFinished = vm::onPenaltyShootoutFinished,
                onBack = vm::navigateBackToHome,
            )
        }

        AppScreen.CupBracket -> activeCup?.let { bracket ->
            CupBracketScreen(
                bracket = bracket,
                onPlayMatch = vm::playCupMatch,
                onAbandonCup = vm::abandonCup,
                onBack = vm::navigateBackToHome,
            )
        }

        AppScreen.MatchSummary -> lastResult?.let { result ->
            MatchSummaryScreen(
                result = result,
                cupBannerMessage = cupWinnerMessage,
                onContinue = vm::afterMatchSummaryContinue,
                onRematch = vm::rematch,
            )
        }

        AppScreen.SquadLab -> SquadLabScreen(
            squad = labSquad,
            savedSquads = savedSquads,
            onFormationChange = vm::updateLabFormation,
            onReplacePlayer = vm::replaceLabPlayer,
            onSetCaptain = vm::setLabCaptain,
            onSaveSquad = vm::saveLabSquad,
            onLoadSquad = vm::loadSavedSquadIntoLab,
            onDeleteSquad = vm::deleteSavedSquad,
            onAutoFill = vm::autoFillLabSquad,
            onPlayWithSquad = { squad, diff -> vm.startQuickMatchWithSquad(squad, diff) },
            onBack = vm::navigateBackToHome,
        )
    }
}

@Composable
private fun ArenaBottomBar(
    selected: MainTab,
    onSelect: (MainTab) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(ArenaBackground.copy(alpha = 0.96f))
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        HorizontalDivider(color = ArenaBorder.copy(alpha = 0.65f), thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            MainTab.entries.forEach { tab ->
                val isActive = tab == selected
                val icon: ImageVector = when (tab) {
                    MainTab.PLAY -> if (isActive) Icons.Rounded.Home else Icons.Outlined.Home
                    MainTab.CUP -> if (isActive) Icons.Rounded.EmojiEvents else Icons.Outlined.EmojiEvents
                    MainTab.PLAYERS -> if (isActive) Icons.Rounded.Person else Icons.Outlined.Person
                    MainTab.STATS -> if (isActive) Icons.Rounded.BarChart else Icons.Outlined.BarChart
                    MainTab.SETTINGS -> if (isActive) Icons.Rounded.Settings else Icons.Outlined.Settings
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(tab) }
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                        tint = if (isActive) EmeraldPrimary else TextMuted,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isActive) EmeraldPrimary else TextMuted,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}
