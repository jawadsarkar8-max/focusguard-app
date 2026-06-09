package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FocusDao {
    // User Stats
    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    fun getUserStatsFlow(): Flow<UserStats?>

    @Query("SELECT * FROM user_stats WHERE id = 1 LIMIT 1")
    suspend fun getUserStats(): UserStats?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveUserStats(stats: UserStats)

    // Focus Sessions Log
    @Query("SELECT * FROM focus_sessions ORDER BY timestamp DESC")
    fun getSessions(): Flow<List<FocusSessionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: FocusSessionLog)

    // Blocked Apps list
    @Query("SELECT * FROM blocked_apps ORDER BY usageMinsToday DESC")
    fun getBlockedAppsFlow(): Flow<List<BlockedApp>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<BlockedApp>)

    @Query("UPDATE blocked_apps SET isCurrentlyBlocked = :isBlocked WHERE packageName = :packageName")
    suspend fun updateAppBlockState(packageName: String, isBlocked: Boolean)

    // Rewards Items Store
    @Query("SELECT * FROM reward_items ORDER BY type ASC, costPoints ASC")
    fun getRewardsFlow(): Flow<List<RewardItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRewards(rewards: List<RewardItem>)

    @Query("UPDATE reward_items SET isUnlocked = 1 WHERE id = :rewardId")
    suspend fun unlockRewardItem(rewardId: String)
}
