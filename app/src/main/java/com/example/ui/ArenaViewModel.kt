package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ArenaRepository
import com.example.data.LegendsDatabase
import com.example.data.local.ArenaDatabase
import com.example.data.local.MatchRecordEntity
import com.example.data.local.PlayerGoalStatEntity
import com.example.data.local.SavedSquadEntity
import com.example.data.model.AchievementDef
import com.example.data.model.CupBracketDto
import com.example.data.model.CupMatchDto
import com.example.data.model.CupTeamDto
import com.example.data.model.Difficulty
import com.example.data.model.FootballPlayer
import com.example.data.model.Formation
import com.example.data.model.GameMode
import com.example.data.model.MainTab
import com.example.data.model.MatchResult
import com.example.data.model.PassAndPlayStyle
import com.example.data.model.Position
import com.example.data.model.Squad
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

sealed interface AppScreen {
    data object Home : AppScreen
    data object Draft : AppScreen
    data object LiveMatch : AppScreen
    data object TacticalDuel : AppScreen
    data object PenaltyShootout : AppScreen
    data object CupBracket : AppScreen
    data object MatchSummary : AppScreen
    data object SquadLab : AppScreen
}

data class DraftState(
    val mode: GameMode = GameMode.VS_CPU,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val passAndPlayStyle: PassAndPlayStyle = PassAndPlayStyle.TACTICAL_DUEL,
    val cupSize: Int = 4,
    val formation: Formation = Formation.F433,
    val isPlayerOneTurn: Boolean = true,
    val pickRound: Int = 0, // 0..10 (11 starters each)
    val homePicks: List<FootballPlayer> = emptyList(),
    val awayPicks: List<FootballPlayer> = emptyList(),
    val currentOptions: List<FootballPlayer> = emptyList(),
    val homeTeamName: String = "Roohu XI",
    val awayTeamName: String = "Rival XI",
    val isComplete: Boolean = false,
) {
    val totalStarters = 11
    val currentNeededPosition: Position
        get() = formation.slotPositions().getOrElse(pickRound) { Position.MF }
}

data class ActiveMatchConfig(
    val mode: GameMode,
    val difficulty: Difficulty,
    val homeSquad: Squad,
    val awaySquad: Squad,
    val isPassAndPlayLive: Boolean = false,
    val cupMatchId: String? = null,
    val isStandalonePenalty: Boolean = false,
)

class ArenaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = ArenaDatabase.getInstance(application)
    val repository = ArenaRepository(application, db.arenaDao())

    private val _selectedTab = MutableStateFlow(MainTab.PLAY)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Home)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _draftState = MutableStateFlow(DraftState())
    val draftState: StateFlow<DraftState> = _draftState.asStateFlow()

    private val _activeMatch = MutableStateFlow<ActiveMatchConfig?>(null)
    val activeMatch: StateFlow<ActiveMatchConfig?> = _activeMatch.asStateFlow()

    private val _lastResult = MutableStateFlow<MatchResult?>(null)
    val lastResult: StateFlow<MatchResult?> = _lastResult.asStateFlow()

    private val _pendingCupWinnerMessage = MutableStateFlow<String?>(null)
    val pendingCupWinnerMessage: StateFlow<String?> = _pendingCupWinnerMessage.asStateFlow()

    // Observed flows
    val settings: StateFlow<UserSettings> = repository.settings
    val recentMatches: StateFlow<List<MatchRecordEntity>> = repository.recentMatches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val topScorers: StateFlow<List<PlayerGoalStatEntity>> = repository.topScorers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val allPlayerStats: StateFlow<List<PlayerGoalStatEntity>> = repository.allPlayerStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val unlockedAchievementIds: StateFlow<Set<String>> = repository.unlockedAchievementIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
    val activeCup: StateFlow<CupBracketDto?> = repository.activeCup
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val savedSquads: StateFlow<List<SavedSquadEntity>> = repository.savedSquads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Editable Dream XI inside Squad Lab
    private val _labSquad = MutableStateFlow(LegendsDatabase.buildLegendaryXI())
    val labSquad: StateFlow<Squad> = _labSquad.asStateFlow()

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
    }

    fun navigateBackToHome() {
        _currentScreen.value = AppScreen.Home
    }

    fun startDraft(
        mode: GameMode,
        difficulty: Difficulty,
        cupSize: Int = 4,
        passAndPlayStyle: PassAndPlayStyle = PassAndPlayStyle.TACTICAL_DUEL,
    ) {
        val currentSettings = settings.value
        val formation = currentSettings.defaultFormation
        val p1Name = currentSettings.playerOneName
        val p2Name = if (mode == GameMode.PASS_AND_PLAY) currentSettings.playerTwoName else LegendsDatabase.cpuClubNames.random()
        val firstSlot = formation.slotPositions().first()
        val options = LegendsDatabase.generateDraftOptions(firstSlot, emptySet(), 5)

        _draftState.value = DraftState(
            mode = mode,
            difficulty = difficulty,
            passAndPlayStyle = passAndPlayStyle,
            cupSize = cupSize,
            formation = formation,
            isPlayerOneTurn = true,
            pickRound = 0,
            homePicks = emptyList(),
            awayPicks = emptyList(),
            currentOptions = options,
            homeTeamName = p1Name,
            awayTeamName = p2Name,
            isComplete = false,
        )
        _currentScreen.value = AppScreen.Draft
    }

    fun startQuickMatchWithSquad(
        squad: Squad,
        difficulty: Difficulty,
        mode: GameMode = GameMode.VS_CPU,
        passAndPlayStyle: PassAndPlayStyle = PassAndPlayStyle.LIVE_PITCH,
    ) {
        val rivalIds = squad.starters.map { it.id }.toSet()
        val awaySquad = LegendsDatabase.buildAutoSquad(
            name = if (mode == GameMode.PASS_AND_PLAY) settings.value.playerTwoName else LegendsDatabase.cpuClubNames.random(),
            formation = Formation.entries.random(),
            excludeIds = rivalIds,
            powerBias = difficulty.aiSkillFactor.coerceIn(0.65f, 1.0f),
        )
        _activeMatch.value = ActiveMatchConfig(
            mode = mode,
            difficulty = difficulty,
            homeSquad = squad,
            awaySquad = awaySquad,
            isPassAndPlayLive = mode == GameMode.PASS_AND_PLAY && passAndPlayStyle == PassAndPlayStyle.LIVE_PITCH,
        )
        _currentScreen.value = if (mode == GameMode.PASS_AND_PLAY && passAndPlayStyle == PassAndPlayStyle.TACTICAL_DUEL) {
            AppScreen.TacticalDuel
        } else {
            AppScreen.LiveMatch
        }
    }

    fun startStandalonePenaltyDuel(
        mode: GameMode,
        difficulty: Difficulty,
        homeSquad: Squad = LegendsDatabase.buildLegendaryXI(),
    ) {
        val awaySquad = LegendsDatabase.buildAutoSquad(
            name = if (mode == GameMode.PASS_AND_PLAY) settings.value.playerTwoName else "Apex Legends",
            excludeIds = homeSquad.starters.map { it.id }.toSet(),
            powerBias = difficulty.aiSkillFactor.coerceIn(0.65f, 1.0f),
        )
        _activeMatch.value = ActiveMatchConfig(
            mode = mode,
            difficulty = difficulty,
            homeSquad = homeSquad,
            awaySquad = awaySquad,
            isStandalonePenalty = true,
        )
        _currentScreen.value = AppScreen.PenaltyShootout
    }

    fun openSquadLab() {
        _currentScreen.value = AppScreen.SquadLab
    }

    fun updateLabFormation(formation: Formation) {
        val current = _labSquad.value
        _labSquad.value = current.copy(formation = formation)
    }

    fun replaceLabPlayer(slotIndex: Int, newPlayer: FootballPlayer) {
        val current = _labSquad.value
        val starters = current.starters.toMutableList()
        val existingIdx = starters.indexOfFirst { it.id == newPlayer.id }
        if (existingIdx >= 0 && existingIdx != slotIndex) {
            val displaced = starters[slotIndex]
            starters[existingIdx] = displaced
            starters[slotIndex] = newPlayer
        } else if (slotIndex in starters.indices) {
            starters[slotIndex] = newPlayer
        }
        _labSquad.value = current.copy(starters = starters)
    }

    fun setLabCaptain(playerId: String) {
        _labSquad.value = _labSquad.value.copy(captainId = playerId)
    }

    fun saveLabSquad(customName: String) {
        val squad = _labSquad.value.copy(name = customName.trim().ifBlank { "My Dream XI" })
        _labSquad.value = squad
        viewModelScope.launch {
            repository.saveCustomSquad(squad)
        }
    }

    fun loadSavedSquadIntoLab(entity: SavedSquadEntity) {
        repository.entityToSquad(entity)?.let { _labSquad.value = it }
    }

    fun deleteSavedSquad(id: Int) {
        viewModelScope.launch { repository.deleteSavedSquad(id) }
    }

    fun autoFillLabSquad() {
        _labSquad.value = LegendsDatabase.buildAutoSquad(
            name = settings.value.playerOneName,
            formation = _labSquad.value.formation,
            powerBias = 0.96f,
        )
    }

    fun changeDraftFormation(formation: Formation) {
        val ds = _draftState.value
        if (ds.homePicks.isNotEmpty() || ds.awayPicks.isNotEmpty()) return
        val firstSlot = formation.slotPositions().first()
        _draftState.value = ds.copy(
            formation = formation,
            currentOptions = LegendsDatabase.generateDraftOptions(firstSlot, emptySet(), 5),
        )
    }

    fun makeDraftPick(player: FootballPlayer) {
        val ds = _draftState.value
        if (ds.isComplete) return

        val used = (ds.homePicks + ds.awayPicks).map { it.id }.toMutableSet()
        used.add(player.id)

        if (ds.mode == GameMode.PASS_AND_PLAY) {
            if (ds.isPlayerOneTurn) {
                val newHome = ds.homePicks + player
                val nextOpts = LegendsDatabase.generateDraftOptions(ds.currentNeededPosition, used, 5)
                _draftState.value = ds.copy(
                    homePicks = newHome,
                    isPlayerOneTurn = false,
                    currentOptions = nextOpts,
                )
            } else {
                val newAway = ds.awayPicks + player
                val nextRound = ds.pickRound + 1
                if (nextRound >= ds.totalStarters) {
                    _draftState.value = ds.copy(awayPicks = newAway, isComplete = true, currentOptions = emptyList())
                } else {
                    val nextPos = ds.formation.slotPositions().getOrElse(nextRound) { Position.MF }
                    val nextOpts = LegendsDatabase.generateDraftOptions(nextPos, used, 5)
                    _draftState.value = ds.copy(
                        awayPicks = newAway,
                        pickRound = nextRound,
                        isPlayerOneTurn = true,
                        currentOptions = nextOpts,
                    )
                }
            }
        } else {
            // vs CPU or Cup: P1 picks, CPU immediately auto-picks matching slot
            val newHome = ds.homePicks + player
            val pos = ds.currentNeededPosition
            val cpuPool = LegendsDatabase.allPlayers
                .filter { it.position == pos && it.id !in used }
                .sortedByDescending { it.rating }
            val maxIdx = ((1f - ds.difficulty.aiSkillFactor.coerceIn(0.6f, 0.96f) * 0.78f) * cpuPool.size)
                .toInt()
                .coerceIn(3, cpuPool.size.coerceAtLeast(1))
            val cpuPick = cpuPool.take(maxIdx).randomOrNull()
                ?: LegendsDatabase.allPlayers.first { it.id !in used }
            used.add(cpuPick.id)
            val newAway = ds.awayPicks + cpuPick
            val nextRound = ds.pickRound + 1

            if (nextRound >= ds.totalStarters) {
                _draftState.value = ds.copy(
                    homePicks = newHome,
                    awayPicks = newAway,
                    isComplete = true,
                    currentOptions = emptyList(),
                )
            } else {
                val nextPos = ds.formation.slotPositions().getOrElse(nextRound) { Position.MF }
                val nextOpts = LegendsDatabase.generateDraftOptions(nextPos, used, 5)
                _draftState.value = ds.copy(
                    homePicks = newHome,
                    awayPicks = newAway,
                    pickRound = nextRound,
                    isPlayerOneTurn = true,
                    currentOptions = nextOpts,
                )
            }
        }
    }

    fun autoCompleteDraft() {
        var safety = 0
        while (!_draftState.value.isComplete && safety < 30) {
            val pick = _draftState.value.currentOptions.firstOrNull() ?: break
            makeDraftPick(pick)
            safety++
        }
    }

    fun launchMatchFromDraft() {
        val ds = _draftState.value
        val usedIds = (ds.homePicks + ds.awayPicks).map { it.id }.toMutableSet()
        val homeBench = LegendsDatabase.allPlayers.filter { it.id !in usedIds }
            .sortedByDescending { it.rating }.take(24).shuffled().take(5)
        usedIds.addAll(homeBench.map { it.id })
        val awayBench = LegendsDatabase.allPlayers.filter { it.id !in usedIds }
            .sortedByDescending { it.rating }.take(24).shuffled().take(5)

        val homeSquad = Squad(
            name = ds.homeTeamName,
            starters = ds.homePicks,
            bench = homeBench,
            formation = ds.formation,
            captainId = ds.homePicks.maxByOrNull { it.rating }?.id,
        )
        val awaySquad = Squad(
            name = ds.awayTeamName,
            starters = ds.awayPicks,
            bench = awayBench,
            formation = ds.formation,
            captainId = ds.awayPicks.maxByOrNull { it.rating }?.id,
        )

        if (ds.mode == GameMode.CUP_4 || ds.mode == GameMode.CUP_8) {
            createAndOpenCup(ds.cupSize, ds.difficulty, homeSquad, awaySquad)
        } else {
            _activeMatch.value = ActiveMatchConfig(
                mode = ds.mode,
                difficulty = ds.difficulty,
                homeSquad = homeSquad,
                awaySquad = awaySquad,
                isPassAndPlayLive = ds.mode == GameMode.PASS_AND_PLAY && ds.passAndPlayStyle == PassAndPlayStyle.LIVE_PITCH,
            )
            _currentScreen.value = if (ds.mode == GameMode.PASS_AND_PLAY && ds.passAndPlayStyle == PassAndPlayStyle.TACTICAL_DUEL) {
                AppScreen.TacticalDuel
            } else {
                AppScreen.LiveMatch
            }
        }
    }

    private fun createAndOpenCup(size: Int, difficulty: Difficulty, humanSquad: Squad, roundOneRival: Squad) {
        val teams = mutableListOf<CupTeamDto>()
        val usedIds = (humanSquad.starters + roundOneRival.starters).map { it.id }.toMutableSet()

        teams.add(
            CupTeamDto(
                id = "team_human",
                name = humanSquad.name,
                isHuman = true,
                playerIds = humanSquad.starters.map { it.id },
                captainId = humanSquad.captainId,
                formationName = humanSquad.formation.name,
            )
        )
        teams.add(
            CupTeamDto(
                id = "team_r1",
                name = roundOneRival.name,
                isHuman = false,
                playerIds = roundOneRival.starters.map { it.id },
                captainId = roundOneRival.captainId,
                formationName = roundOneRival.formation.name,
            )
        )

        val remainingNames = LegendsDatabase.cpuClubNames.filter { it != roundOneRival.name }.shuffled()
        for (i in 2 until size) {
            val aiSquad = LegendsDatabase.buildAutoSquad(
                name = remainingNames.getOrElse(i - 2) { "Club $i" },
                formation = Formation.entries.random(),
                excludeIds = usedIds,
                powerBias = difficulty.aiSkillFactor.coerceIn(0.65f, 0.98f),
            )
            usedIds.addAll(aiSquad.starters.map { it.id })
            teams.add(
                CupTeamDto(
                    id = "team_ai_$i",
                    name = aiSquad.name,
                    isHuman = false,
                    playerIds = aiSquad.starters.map { it.id },
                    captainId = aiSquad.captainId,
                    formationName = aiSquad.formation.name,
                )
            )
        }

        val matches = mutableListOf<CupMatchDto>()
        if (size == 4) {
            matches.add(CupMatchDto("sf_0", 0, "Semi-Final 1", 0, teams[0].id, teams[1].id))
            matches.add(CupMatchDto("sf_1", 0, "Semi-Final 2", 1, teams[2].id, teams[3].id))
            matches.add(CupMatchDto("final", 1, "Final", 0, null, null))
        } else {
            matches.add(CupMatchDto("qf_0", 0, "Quarter-Final 1", 0, teams[0].id, teams[1].id))
            matches.add(CupMatchDto("qf_1", 0, "Quarter-Final 2", 1, teams[2].id, teams[3].id))
            matches.add(CupMatchDto("qf_2", 0, "Quarter-Final 3", 2, teams[4].id, teams[5].id))
            matches.add(CupMatchDto("qf_3", 0, "Quarter-Final 4", 3, teams[6].id, teams[7].id))
            matches.add(CupMatchDto("sf_0", 1, "Semi-Final 1", 0, null, null))
            matches.add(CupMatchDto("sf_1", 1, "Semi-Final 2", 1, null, null))
            matches.add(CupMatchDto("final", 2, "Final", 0, null, null))
        }

        val bracket = CupBracketDto(
            id = UUID.randomUUID().toString(),
            size = size,
            difficultyName = difficulty.name,
            teams = teams,
            matches = matches,
        )
        _pendingCupWinnerMessage.value = null
        viewModelScope.launch { repository.saveCup(bracket) }
        _currentScreen.value = AppScreen.CupBracket
    }

    fun openActiveCup() {
        _currentScreen.value = AppScreen.CupBracket
    }

    fun abandonCup() {
        viewModelScope.launch { repository.clearCup() }
        _currentScreen.value = AppScreen.Home
    }

    fun playCupMatch(match: CupMatchDto) {
        val bracket = activeCup.value ?: return
        val teamA = bracket.teams.find { it.id == match.teamAId } ?: return
        val teamB = bracket.teams.find { it.id == match.teamBId } ?: return
        val difficulty = Difficulty.entries.find { it.name == bracket.difficultyName } ?: Difficulty.NORMAL

        val humanFirst = teamA.isHuman
        val homeDto = if (humanFirst) teamA else teamB
        val awayDto = if (humanFirst) teamB else teamA

        val homeSquad = dtoToSquad(homeDto)
        val awaySquad = dtoToSquad(awayDto)
        _activeMatch.value = ActiveMatchConfig(
            mode = if (bracket.size == 4) GameMode.CUP_4 else GameMode.CUP_8,
            difficulty = difficulty,
            homeSquad = homeSquad,
            awaySquad = awaySquad,
            cupMatchId = match.id,
        )
        _currentScreen.value = AppScreen.LiveMatch
    }

    private fun dtoToSquad(dto: CupTeamDto): Squad {
        val starters = dto.playerIds.mapNotNull { LegendsDatabase.byId(it) }
        val used = starters.map { it.id }.toSet()
        val bench = LegendsDatabase.allPlayers.filter { it.id !in used }
            .sortedByDescending { it.rating }.take(20).shuffled().take(5)
        val formation = Formation.entries.find { it.name == dto.formationName } ?: Formation.F433
        return Squad(
            name = dto.name,
            starters = starters,
            bench = bench,
            formation = formation,
            captainId = dto.captainId,
        )
    }

    fun onLiveMatchFinished(rawResult: MatchResult) {
        val config = _activeMatch.value ?: return
        // If Cup knockout ended in a draw, go straight to Penalty Shootout tiebreaker!
        if (config.cupMatchId != null && rawResult.isDraw) {
            _lastResult.value = rawResult
            _currentScreen.value = AppScreen.PenaltyShootout
            return
        }
        finalizeMatchResult(rawResult, wonCup = false)
    }

    fun onPenaltyShootoutFinished(homePen: Int, awayPen: Int) {
        val config = _activeMatch.value ?: return
        val baseResult = _lastResult.value?.takeIf { !config.isStandalonePenalty }
        val homeWon = homePen > awayPen

        val finalResult = if (baseResult != null) {
            baseResult.copy(
                homePenScore = homePen,
                awayPenScore = awayPen,
                homeWon = homeWon,
                isDraw = false,
            )
        } else {
            MatchResult(
                mode = config.mode,
                difficulty = config.difficulty,
                homeTeamName = config.homeSquad.name,
                awayTeamName = config.awaySquad.name,
                homeScore = 0,
                awayScore = 0,
                homePenScore = homePen,
                awayPenScore = awayPen,
                homeWon = homeWon,
                isDraw = false,
                homeAvgRating = config.homeSquad.avgRating,
                cupMatchId = config.cupMatchId,
            )
        }
        finalizeMatchResult(finalResult, wonCup = false)
    }

    private fun finalizeMatchResult(result: MatchResult, wonCup: Boolean) {
        val config = _activeMatch.value ?: return
        viewModelScope.launch {
            var liftedCup = wonCup
            if (result.cupMatchId != null) {
                liftedCup = advanceCupBracket(result)
            }
            val newlyUnlocked = repository.recordMatchResult(
                result = result,
                homeSquad = config.homeSquad,
                wonCup = liftedCup,
            )
            _lastResult.value = result.copy(newlyUnlockedAchievements = newlyUnlocked)
            _currentScreen.value = AppScreen.MatchSummary
        }
    }

    private suspend fun advanceCupBracket(result: MatchResult): Boolean {
        val bracket = activeCup.value ?: return false
        val matches = bracket.matches.toMutableList()
        val matchIdx = matches.indexOfFirst { it.id == result.cupMatchId }
        if (matchIdx < 0) return false
        val target = matches[matchIdx]

        val teamA = bracket.teams.find { it.id == target.teamAId }
        val teamB = bracket.teams.find { it.id == target.teamBId }
        val humanIsA = teamA?.isHuman == true
        val scoreA = if (humanIsA) result.homeScore else result.awayScore
        val scoreB = if (humanIsA) result.awayScore else result.homeScore
        val penA = if (humanIsA) result.homePenScore else result.awayPenScore
        val penB = if (humanIsA) result.awayPenScore else result.homePenScore
        val winnerId = if (result.homeWon) {
            if (humanIsA) teamA?.id else teamB?.id
        } else {
            if (humanIsA) teamB?.id else teamA?.id
        }

        matches[matchIdx] = target.copy(
            scoreA = scoreA,
            scoreB = scoreB,
            penA = penA,
            penB = penB,
            winnerId = winnerId,
        )

        // Simulate other undecided matches in the same round
        val rng = Random(System.nanoTime())
        for (i in matches.indices) {
            val m = matches[i]
            if (m.round == target.round && m.winnerId == null && m.teamAId != null && m.teamBId != null) {
                val sa = rng.nextInt(0, 4)
                val sb = rng.nextInt(0, 4)
                val pa = if (sa == sb) rng.nextInt(3, 6) else null
                val pb = if (sa == sb) {
                    var p = rng.nextInt(3, 6)
                    if (p == pa) p = (pa ?: 4) - 1
                    p
                } else null
                val wId = if (sa > sb || (sa == sb && (pa ?: 0) > (pb ?: 0))) m.teamAId else m.teamBId
                matches[i] = m.copy(scoreA = sa, scoreB = sb, penA = pa, penB = pb, winnerId = wId)
            }
        }

        // Propagate winners to next round
        val currentRoundMatches = matches.filter { it.round == target.round }.sortedBy { it.slotIndex }
        val nextRound = target.round + 1
        val nextRoundMatches = matches.filter { it.round == nextRound }.sortedBy { it.slotIndex }
        if (nextRoundMatches.isNotEmpty()) {
            nextRoundMatches.forEachIndexed { idx, nm ->
                val w1 = currentRoundMatches.getOrNull(idx * 2)?.winnerId
                val w2 = currentRoundMatches.getOrNull(idx * 2 + 1)?.winnerId
                val mGlobalIdx = matches.indexOfFirst { it.id == nm.id }
                if (mGlobalIdx >= 0) {
                    matches[mGlobalIdx] = nm.copy(teamAId = w1, teamBId = w2)
                }
            }
        }

        val finalMatch = matches.maxByOrNull { it.round }
        val championId = finalMatch?.winnerId
        val updated = bracket.copy(matches = matches, championId = championId)
        repository.saveCup(updated)

        val humanWonCup = championId == "team_human"
        if (humanWonCup) {
            _pendingCupWinnerMessage.value = "🏆 ${result.homeTeamName} lifted the ${bracket.size}-Team Cup!"
        }
        return humanWonCup
    }

    fun afterMatchSummaryContinue() {
        val result = _lastResult.value
        if (result?.cupMatchId != null && activeCup.value != null) {
            _currentScreen.value = AppScreen.CupBracket
        } else {
            _currentScreen.value = AppScreen.Home
        }
    }

    fun rematch() {
        val cfg = _activeMatch.value ?: return
        _currentScreen.value = when {
            cfg.isStandalonePenalty -> AppScreen.PenaltyShootout
            cfg.mode == GameMode.PASS_AND_PLAY && _draftState.value.passAndPlayStyle == PassAndPlayStyle.TACTICAL_DUEL -> AppScreen.TacticalDuel
            else -> AppScreen.LiveMatch
        }
    }

    fun resetAllStats() {
        viewModelScope.launch { repository.resetAllStats() }
    }
}
