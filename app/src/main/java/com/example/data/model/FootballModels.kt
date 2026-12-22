package com.example.data.model

import com.squareup.moshi.JsonClass

enum class Position(val code: String, val label: String) {
    GK("GK", "Goalkeeper"),
    DF("DF", "Defender"),
    MF("MF", "Midfielder"),
    FW("FW", "Forward"),
}

enum class Difficulty(
    val label: String,
    val aiSkillFactor: Float,
    val reactionRate: Float,
    val description: String,
) {
    BEGINNER("Beginner", 0.72f, 0.55f, "Relaxed AI pressing & tempo"),
    NORMAL("Normal", 0.88f, 0.74f, "Balanced tactical challenge"),
    PROFESSIONAL("Professional", 1.00f, 0.88f, "Sharp passing & tight marking"),
    LEGENDARY("Legendary", 1.13f, 0.98f, "Relentless elite stadium AI"),
}

enum class Formation(
    val label: String,
    val dfCount: Int,
    val mfCount: Int,
    val fwCount: Int,
    // Normalized coordinates (x in 0..1 left-to-right, y in 0..1 bottom-to-top from own goal to opp goal)
    val homeSlots: List<Pair<Float, Float>>,
) {
    F433(
        label = "4-3-3",
        dfCount = 4, mfCount = 3, fwCount = 3,
        homeSlots = listOf(
            // GK
            0.50f to 0.08f,
            // 4 DF
            0.14f to 0.24f, 0.37f to 0.21f, 0.63f to 0.21f, 0.86f to 0.24f,
            // 3 MF
            0.25f to 0.45f, 0.50f to 0.40f, 0.75f to 0.45f,
            // 3 FW
            0.20f to 0.70f, 0.50f to 0.74f, 0.80f to 0.70f,
        ),
    ),
    F442(
        label = "4-4-2",
        dfCount = 4, mfCount = 4, fwCount = 2,
        homeSlots = listOf(
            0.50f to 0.08f,
            0.14f to 0.24f, 0.37f to 0.21f, 0.63f to 0.21f, 0.86f to 0.24f,
            0.16f to 0.48f, 0.38f to 0.43f, 0.62f to 0.43f, 0.84f to 0.48f,
            0.35f to 0.73f, 0.65f to 0.73f,
        ),
    ),
    F4231(
        label = "4-2-3-1",
        dfCount = 4, mfCount = 5, fwCount = 1,
        homeSlots = listOf(
            0.50f to 0.08f,
            0.14f to 0.24f, 0.37f to 0.21f, 0.63f to 0.21f, 0.86f to 0.24f,
            0.35f to 0.38f, 0.65f to 0.38f,
            0.20f to 0.56f, 0.50f to 0.58f, 0.80f to 0.56f,
            0.50f to 0.76f,
        ),
    ),
    F352(
        label = "3-5-2",
        dfCount = 3, mfCount = 5, fwCount = 2,
        homeSlots = listOf(
            0.50f to 0.08f,
            0.24f to 0.22f, 0.50f to 0.19f, 0.76f to 0.22f,
            0.12f to 0.47f, 0.32f to 0.41f, 0.50f to 0.50f, 0.68f to 0.41f, 0.88f to 0.47f,
            0.35f to 0.73f, 0.65f to 0.73f,
        ),
    ),
    ;

    fun slotPositions(): List<Position> =
        listOf(Position.GK) +
            List(dfCount) { Position.DF } +
            List(mfCount) { Position.MF } +
            List(fwCount) { Position.FW }
}

enum class GameMode(val label: String) {
    VS_CPU("vs CPU"),
    PASS_AND_PLAY("Pass & Play"),
    CUP_4("4-Team Cup"),
    CUP_8("8-Team Cup"),
    PENALTY_DUEL("Penalty Duel"),
}

enum class PassAndPlayStyle(val label: String, val subtitle: String) {
    TACTICAL_DUEL("Tactical Duel", "Turn-based strategy showdown on one device"),
    LIVE_PITCH("Live Pitch", "Shared manual control switching with possession"),
}

enum class Mentality(val label: String, val short: String, val attackBias: Float) {
    DEFEND("Defend", "DEF", -0.09f),
    BALANCED("Balanced", "BAL", 0f),
    ATTACK("Attack", "ATK", 0.09f),
    ALL_OUT("All-Out", "ALL", 0.15f),
}

enum class PitchTheme(val label: String) {
    EMERALD("Night Emerald"),
    DAYLIGHT("Stadium Day"),
    MIDNIGHT("Midnight Teal"),
}

enum class MatchSpeed(val label: String, val multiplier: Float) {
    NORMAL("1x", 1f),
    FAST("1.6x", 1.6f),
}

enum class PreferredFoot(val label: String) {
    RIGHT("Right"),
    LEFT("Left"),
    BOTH("Both"),
}

data class FootballPlayer(
    val id: String,
    val name: String,
    val fullName: String,
    val number: Int,
    val rating: Int,
    val position: Position,
    val country: String,
    val countryCode: String,
    val flag: String,
    val birthYear: Int,
    val pace: Int,
    val shooting: Int,
    val passing: Int,
    val dribbling: Int,
    val defending: Int,
    val physical: Int,
    val foot: PreferredFoot = PreferredFoot.RIGHT,
    val trait: String = "Legend",
    val era: String = "Icon",
) {
    val shortName: String
        get() = if (name.length > 12) name.substringAfterLast(" ") else name
}

data class Squad(
    val name: String,
    val starters: List<FootballPlayer>,
    val bench: List<FootballPlayer> = emptyList(),
    val formation: Formation = Formation.F433,
    val captainId: String? = starters.maxByOrNull { it.rating }?.id,
    val mentality: Mentality = Mentality.BALANCED,
) {
    val avgRating: Int
        get() = if (starters.isEmpty()) 0 else starters.map { it.rating }.average().toInt()

    val chemistry: Int
        get() {
            if (starters.size < 2) return 50
            val slotPositions = formation.slotPositions()
            var posMatch = 0
            starters.forEachIndexed { i, p ->
                if (i < slotPositions.size && p.position == slotPositions[i]) posMatch += 6
                else posMatch += 3
            }
            val countryCounts = starters.groupingBy { it.countryCode }.eachCount()
            val nationLinks = countryCounts.values.sumOf { count -> if (count >= 2) (count - 1) * 5 else 0 }
            val eraCounts = starters.groupingBy { it.era }.eachCount()
            val eraLinks = eraCounts.values.sumOf { count -> if (count >= 3) (count - 1) * 2 else 0 }
            val captainBonus = if (captainId != null && starters.any { it.id == captainId }) 4 else 0
            return (posMatch + nationLinks + eraLinks + captainBonus).coerceIn(40, 100)
        }
}

@JsonClass(generateAdapter = true)
data class CupTeamDto(
    val id: String,
    val name: String,
    val isHuman: Boolean,
    val playerIds: List<String>,
    val captainId: String?,
    val formationName: String,
)

@JsonClass(generateAdapter = true)
data class CupMatchDto(
    val id: String,
    val round: Int, // 0 = QF (8-team) or SF (4-team), 1 = next, etc.
    val roundName: String,
    val slotIndex: Int,
    val teamAId: String?,
    val teamBId: String?,
    val scoreA: Int? = null,
    val scoreB: Int? = null,
    val penA: Int? = null,
    val penB: Int? = null,
    val winnerId: String? = null,
)

@JsonClass(generateAdapter = true)
data class CupBracketDto(
    val id: String,
    val size: Int,
    val difficultyName: String,
    val teams: List<CupTeamDto>,
    val matches: List<CupMatchDto>,
    val championId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

data class GoalEvent(
    val minute: Int,
    val scorerId: String,
    val scorerName: String,
    val scorerNumber: Int,
    val isHome: Boolean,
    val isPenalty: Boolean = false,
    val assistName: String? = null,
)

data class MatchResult(
    val mode: GameMode,
    val difficulty: Difficulty,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeScore: Int,
    val awayScore: Int,
    val homePenScore: Int? = null,
    val awayPenScore: Int? = null,
    val homePossession: Int = 50,
    val homeShots: Int = 0,
    val awayShots: Int = 0,
    val goals: List<GoalEvent> = emptyList(),
    val homeWon: Boolean,
    val isDraw: Boolean,
    val homeAvgRating: Int = 90,
    val cupMatchId: String? = null,
    val newlyUnlockedAchievements: List<AchievementDef> = emptyList(),
)

data class UserSettings(
    val matchDurationSec: Int = 75,
    val matchSpeed: MatchSpeed = MatchSpeed.NORMAL,
    val defaultFormation: Formation = Formation.F433,
    val pitchTheme: PitchTheme = PitchTheme.EMERALD,
    val hapticsEnabled: Boolean = true,
    val showPlayerNames: Boolean = true,
    val playerOneName: String = "Roohu XI",
    val playerTwoName: String = "Rival XI",
)

enum class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val badgeColorHex: Long,
) {
    FIRST_WIN("first_win", "First win", "Win your very first match", 0xFF3B9EFF),
    WIN_STREAK_3("streak_3", "3 wins in a row", "Win 3 consecutive matches", 0xFFF5A623),
    HAT_TRICK("hat_trick", "Hat-trick hero", "Score 3 goals with one player in a match", 0xFFD9A641),
    PENALTY_WIN("pen_win", "Won on penalties", "Win a match via penalty shootout", 0xFFEF4E4E),
    BEAT_LEGENDARY("beat_leg", "Beat Legendary CPU", "Defeat the CPU on Legendary difficulty", 0xFFF05252),
    CUP_CHAMPION("cup_champ", "Cup champion", "Lift the 4-team or 8-team Cup trophy", 0xFFF4C542),
    PLAY_10("play_10", "Play 10 matches", "Complete 10 full arena matches", 0xFF1AD177),
    PASS_AND_PLAY_WIN("pnp_win", "Pass & Play victor", "Complete an offline 2P Pass & Play duel", 0xFF38BDF8),
    CLEAN_SHEET("clean_sheet", "Iron wall", "Win a match without conceding a goal", 0xFF2BC48A),
    GALACTICO_XI("galactico", "95+ Dream XI", "Win a match with an average 95+ rated XI", 0xFFA855F7),
}

enum class MainTab(val label: String) {
    PLAY("Play"),
    CUP("Cup"),
    PLAYERS("Players"),
    STATS("Stats"),
    SETTINGS("Settings"),
}
