package com.example.data

import kotlinx.coroutines.flow.Flow

class FocusRepository(private val dao: FocusDao) {

    val userStatsFlow: Flow<UserStats?> = dao.getUserStatsFlow()
    val sessionsFlow: Flow<List<FocusSessionLog>> = dao.getSessions()
    val blockedAppsFlow: Flow<List<BlockedApp>> = dao.getBlockedAppsFlow()
    val rewardsFlow: Flow<List<RewardItem>> = dao.getRewardsFlow()

    suspend fun saveUserStats(stats: UserStats) {
        dao.saveUserStats(stats)
    }

    suspend fun insertSession(session: FocusSessionLog) {
        dao.insertSession(session)
    }

    suspend fun updateAppBlockState(packageName: String, isBlocked: Boolean) {
        dao.updateAppBlockState(packageName, isBlocked)
    }

    suspend fun insertApps(apps: List<BlockedApp>) {
        dao.insertApps(apps)
    }

    suspend fun unlockReward(rewardId: String, cost: Int) {
        val currentStats = dao.getUserStats() ?: UserStats()
        if (currentStats.points >= cost) {
            // Deduct points
            dao.saveUserStats(currentStats.copy(points = currentStats.points - cost))
            // Mark unlocked
            dao.unlockRewardItem(rewardId)
        }
    }

    // Helper to finish a focus session and credit rewards, points and streak increment
    suspend fun finishFocusSession(durationMins: Int, label: String, pointsEarned: Int) {
        // Record log
        val log = FocusSessionLog(
            timestamp = System.currentTimeMillis(),
            durationMinutes = durationMins,
            label = label,
            pointsEarned = pointsEarned
        )
        dao.insertSession(log)

        // Credit User Stats
        val currentStats = dao.getUserStats() ?: UserStats()
        val timeNow = System.currentTimeMillis()
        val yesterdayMillis = timeNow - (86400000 * 1.5).toLong() // 36 hours limit to keep streak alive
        
        var newStreak = currentStats.streakDays
        if (currentStats.lastActiveTimestamp < yesterdayMillis) {
            // Streak reset if last focus was more than 36 hours ago
            newStreak = 1
        } else {
            // If focused last on a different calendar day, we'd increment, otherwise keep same for today.
            // For simplicity, we increment if a session finish occurs and it's been at least 8 hours since last focus.
            if (timeNow - currentStats.lastActiveTimestamp > 8 * 3600 * 1000) {
                newStreak += 1
            }
        }

        dao.saveUserStats(
            currentStats.copy(
                points = currentStats.points + pointsEarned,
                totalFocusMins = currentStats.totalFocusMins + durationMins,
                streakDays = newStreak,
                lastActiveTimestamp = timeNow
            )
        )
    }

    // Toggles the high-level focus shielding mode
    suspend fun setShieldActive(isActive: Boolean) {
        val currentStats = dao.getUserStats() ?: UserStats()
        dao.saveUserStats(currentStats.copy(isShieldActive = isActive))
    }
}
