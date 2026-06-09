package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_stats")
data class UserStats(
    @PrimaryKey val id: Int = 1,
    val points: Int = 1500, // Starting XP
    val streakDays: Int = 5,
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val totalFocusMins: Int = 180,
    val isShieldActive: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val dailyScreenTimeLimitMins: Int = 180,
    val alertsEnabled: Boolean = true
)

@Entity(tableName = "focus_sessions")
data class FocusSessionLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long,
    val durationMinutes: Int,
    val label: String, // "Deep Work", "Tech Detox", "Study Blast", etc.
    val pointsEarned: Int
)

@Entity(tableName = "blocked_apps")
data class BlockedApp(
    @PrimaryKey val packageName: String,
    val appName: String,
    val category: String, // Social, Entertainment, Games, Productive
    val usageMinsToday: Int, // Simulated stats
    val isCurrentlyBlocked: Boolean
)

@Entity(tableName = "reward_items")
data class RewardItem(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val costPoints: Int,
    val type: String, // "SOUND_SCAPE" or "BADGE"
    val isUnlocked: Boolean = false,
    val iconName: String
)
