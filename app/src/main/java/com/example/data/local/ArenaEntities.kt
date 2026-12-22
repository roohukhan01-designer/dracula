package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_records")
data class MatchRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val mode: String,
    val difficulty: String,
    val homeTeamName: String,
    val awayTeamName: String,
    val homeScore: Int,
    val awayScore: Int,
    val homePenScore: Int?,
    val awayPenScore: Int?,
    val won: Boolean,
    val draw: Boolean,
    val topScorerName: String?,
    val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "player_goal_stats")
data class PlayerGoalStatEntity(
    @PrimaryKey val playerId: String,
    val playerName: String,
    val playerNumber: Int,
    val goals: Int = 0,
    val matches: Int = 0,
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_cups")
data class SavedCupEntity(
    @PrimaryKey val id: String = "active_cup",
    val bracketJson: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "saved_squads")
data class SavedSquadEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val formationName: String,
    val starterIdsCsv: String,
    val benchIdsCsv: String,
    val captainId: String?,
    val createdAt: Long = System.currentTimeMillis(),
)
