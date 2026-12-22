package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ArenaDao {
    // Matches
    @Query("SELECT * FROM match_records ORDER BY timestamp DESC LIMIT 50")
    fun getRecentMatches(): Flow<List<MatchRecordEntity>>

    @Query("SELECT * FROM match_records ORDER BY timestamp DESC")
    suspend fun getAllMatchesSync(): List<MatchRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchRecordEntity)

    @Query("DELETE FROM match_records")
    suspend fun clearMatches()

    // Scorers
    @Query("SELECT * FROM player_goal_stats WHERE goals > 0 ORDER BY goals DESC, matches ASC LIMIT 20")
    fun getTopScorers(): Flow<List<PlayerGoalStatEntity>>

    @Query("SELECT * FROM player_goal_stats WHERE playerId = :id LIMIT 1")
    suspend fun getPlayerStatSync(id: String): PlayerGoalStatEntity?

    @Query("SELECT * FROM player_goal_stats")
    fun getAllPlayerStats(): Flow<List<PlayerGoalStatEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerStat(stat: PlayerGoalStatEntity)

    @Query("DELETE FROM player_goal_stats")
    suspend fun clearPlayerStats()

    // Achievements
    @Query("SELECT * FROM achievements")
    fun getUnlockedAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements")
    suspend fun getUnlockedAchievementsSync(): List<AchievementEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(entity: AchievementEntity)

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()

    // Active Cup
    @Query("SELECT * FROM saved_cups WHERE id = 'active_cup' LIMIT 1")
    fun getActiveCup(): Flow<SavedCupEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveActiveCup(cup: SavedCupEntity)

    @Query("DELETE FROM saved_cups WHERE id = 'active_cup'")
    suspend fun clearActiveCup()

    // Saved Squads
    @Query("SELECT * FROM saved_squads ORDER BY createdAt DESC")
    fun getSavedSquads(): Flow<List<SavedSquadEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSquad(squad: SavedSquadEntity)

    @Query("DELETE FROM saved_squads WHERE id = :id")
    suspend fun deleteSquadById(id: Int)
}
