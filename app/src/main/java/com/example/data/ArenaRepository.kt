package com.example.data

import android.content.Context
import com.example.data.local.AchievementEntity
import com.example.data.local.ArenaDao
import com.example.data.local.MatchRecordEntity
import com.example.data.local.PlayerGoalStatEntity
import com.example.data.local.SavedCupEntity
import com.example.data.local.SavedSquadEntity
import com.example.data.model.AchievementDef
import com.example.data.model.CupBracketDto
import com.example.data.model.Difficulty
import com.example.data.model.Formation
import com.example.data.model.GameMode
import com.example.data.model.MatchResult
import com.example.data.model.MatchSpeed
import com.example.data.model.PitchTheme
import com.example.data.model.Squad
import com.example.data.model.UserSettings
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

class ArenaRepository(
    context: Context,
    private val dao: ArenaDao,
) {
    private val prefs = context.getSharedPreferences("roohu_arena_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val cupAdapter = moshi.adapter(CupBracketDto::class.java)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    val recentMatches: Flow<List<MatchRecordEntity>> = dao.getRecentMatches()
    val topScorers: Flow<List<PlayerGoalStatEntity>> = dao.getTopScorers()
    val allPlayerStats: Flow<List<PlayerGoalStatEntity>> = dao.getAllPlayerStats()
    val unlockedAchievementIds: Flow<Set<String>> =
        dao.getUnlockedAchievements().map { list -> list.map { it.id }.toSet() }
    val savedSquads: Flow<List<SavedSquadEntity>> = dao.getSavedSquads()

    val activeCup: Flow<CupBracketDto?> = dao.getActiveCup().map { entity ->
        entity?.let {
            runCatching { cupAdapter.fromJson(it.bracketJson) }.getOrNull()
        }
    }

    private fun loadSettings(): UserSettings = UserSettings(
        matchDurationSec = prefs.getInt("match_duration", 75),
        matchSpeed = MatchSpeed.entries.find { it.name == prefs.getString("match_speed", null) }
            ?: MatchSpeed.NORMAL,
        defaultFormation = Formation.entries.find { it.name == prefs.getString("default_formation", null) }
            ?: Formation.F433,
        pitchTheme = PitchTheme.entries.find { it.name == prefs.getString("pitch_theme", null) }
            ?: PitchTheme.EMERALD,
        hapticsEnabled = prefs.getBoolean("haptics", true),
        showPlayerNames = prefs.getBoolean("show_names", true),
        playerOneName = prefs.getString("p1_name", "Roohu XI") ?: "Roohu XI",
        playerTwoName = prefs.getString("p2_name", "Rival XI") ?: "Rival XI",
    )

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        val next = transform(_settings.value)
        _settings.value = next
        prefs.edit()
            .putInt("match_duration", next.matchDurationSec)
            .putString("match_speed", next.matchSpeed.name)
            .putString("default_formation", next.defaultFormation.name)
            .putString("pitch_theme", next.pitchTheme.name)
            .putBoolean("haptics", next.hapticsEnabled)
            .putBoolean("show_names", next.showPlayerNames)
            .putString("p1_name", next.playerOneName.trim().ifBlank { "Roohu XI" })
            .putString("p2_name", next.playerTwoName.trim().ifBlank { "Rival XI" })
            .apply()
    }

    suspend fun saveCup(bracket: CupBracketDto) {
        val json = cupAdapter.toJson(bracket)
        dao.saveActiveCup(SavedCupEntity(bracketJson = json))
    }

    suspend fun clearCup() {
        dao.clearActiveCup()
    }

    suspend fun saveCustomSquad(squad: Squad) {
        dao.insertSquad(
            SavedSquadEntity(
                name = squad.name,
                formationName = squad.formation.name,
                starterIdsCsv = squad.starters.joinToString(",") { it.id },
                benchIdsCsv = squad.bench.joinToString(",") { it.id },
                captainId = squad.captainId,
            )
        )
    }

    suspend fun deleteSavedSquad(id: Int) {
        dao.deleteSquadById(id)
    }

    fun entityToSquad(entity: SavedSquadEntity): Squad? {
        val starters = entity.starterIdsCsv.split(",").mapNotNull { LegendsDatabase.byId(it) }
        if (starters.size < 11) return null
        val bench = entity.benchIdsCsv.split(",").filter { it.isNotBlank() }.mapNotNull { LegendsDatabase.byId(it) }
        val formation = Formation.entries.find { it.name == entity.formationName } ?: Formation.F433
        return Squad(
            name = entity.name,
            starters = starters,
            bench = bench,
            formation = formation,
            captainId = entity.captainId,
        )
    }

    suspend fun recordMatchResult(
        result: MatchResult,
        homeSquad: Squad,
        wonCup: Boolean = false,
    ): List<AchievementDef> {
        val homeGoals = result.goals.filter { it.isHome }
        val goalsByPlayer = homeGoals.groupingBy { it.scorerId }.eachCount()
        val topScorer = goalsByPlayer.maxByOrNull { it.value }?.let { (id, count) ->
            homeGoals.firstOrNull { it.scorerId == id }?.let { "${it.scorerName} ($count)" }
        }

        dao.insertMatch(
            MatchRecordEntity(
                mode = result.mode.label,
                difficulty = result.difficulty.label,
                homeTeamName = result.homeTeamName,
                awayTeamName = result.awayTeamName,
                homeScore = result.homeScore,
                awayScore = result.awayScore,
                homePenScore = result.homePenScore,
                awayPenScore = result.awayPenScore,
                won = result.homeWon,
                draw = result.isDraw,
                topScorerName = topScorer,
            )
        )

        // Update appearances & goals for home players
        val uniqueHomePlayers = homeSquad.starters
        uniqueHomePlayers.forEach { p ->
            val existing = dao.getPlayerStatSync(p.id)
            val scored = goalsByPlayer[p.id] ?: 0
            dao.upsertPlayerStat(
                PlayerGoalStatEntity(
                    playerId = p.id,
                    playerName = p.name,
                    playerNumber = p.number,
                    goals = (existing?.goals ?: 0) + scored,
                    matches = (existing?.matches ?: 0) + 1,
                )
            )
        }

        // Evaluate achievements
        val alreadyUnlocked = dao.getUnlockedAchievementsSync().map { it.id }.toSet()
        val allMatches = dao.getAllMatchesSync()
        val newlyUnlocked = mutableListOf<AchievementDef>()

        suspend fun checkAndUnlock(def: AchievementDef, condition: Boolean) {
            if (condition && def.id !in alreadyUnlocked) {
                dao.unlockAchievement(AchievementEntity(def.id))
                newlyUnlocked.add(def)
            }
        }

        val currentStreak = computeWinStreak(allMatches)
        checkAndUnlock(AchievementDef.FIRST_WIN, result.homeWon)
        checkAndUnlock(AchievementDef.WIN_STREAK_3, currentStreak >= 3)
        checkAndUnlock(AchievementDef.HAT_TRICK, goalsByPlayer.values.any { it >= 3 })
        checkAndUnlock(AchievementDef.PENALTY_WIN, result.homeWon && result.homePenScore != null)
        checkAndUnlock(
            AchievementDef.BEAT_LEGENDARY,
            result.homeWon && result.difficulty == Difficulty.LEGENDARY && result.mode != GameMode.PASS_AND_PLAY,
        )
        checkAndUnlock(AchievementDef.CUP_CHAMPION, wonCup)
        checkAndUnlock(AchievementDef.PLAY_10, allMatches.size >= 10)
        checkAndUnlock(AchievementDef.PASS_AND_PLAY_WIN, result.mode == GameMode.PASS_AND_PLAY)
        checkAndUnlock(AchievementDef.CLEAN_SHEET, result.homeWon && result.awayScore == 0)
        checkAndUnlock(AchievementDef.GALACTICO_XI, result.homeWon && result.homeAvgRating >= 95)

        return newlyUnlocked
    }

    suspend fun unlockCupChampionOnly(): List<AchievementDef> {
        val already = dao.getUnlockedAchievementsSync().map { it.id }.toSet()
        if (AchievementDef.CUP_CHAMPION.id !in already) {
            dao.unlockAchievement(AchievementEntity(AchievementDef.CUP_CHAMPION.id))
            return listOf(AchievementDef.CUP_CHAMPION)
        }
        return emptyList()
    }

    suspend fun resetAllStats() {
        dao.clearMatches()
        dao.clearPlayerStats()
        dao.clearAchievements()
        dao.clearActiveCup()
    }

    fun computeWinStreak(matches: List<MatchRecordEntity>): Int {
        var streak = 0
        for (m in matches) {
            if (m.won) streak++ else break
        }
        return streak
    }

    companion object {
        fun computeWinRate(wins: Int, losses: Int): Int {
            val total = wins + losses
            return if (total == 0) 0 else ((wins * 100f) / total).toInt()
        }
    }
}
