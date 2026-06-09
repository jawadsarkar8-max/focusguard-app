package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserStats::class,
        FocusSessionLog::class,
        BlockedApp::class,
        RewardItem::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FocusDatabase : RoomDatabase() {
    abstract fun focusDao(): FocusDao

    companion object {
        @Volatile
        private var INSTANCE: FocusDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): FocusDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FocusDatabase::class.java,
                    "focus_guard_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(FocusDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class FocusDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.focusDao())
                }
            }
        }

        suspend fun populateDatabase(dao: FocusDao) {
            // 1. Send default UserStats
            dao.saveUserStats(
                UserStats(
                    id = 1,
                    points = 2150,
                    streakDays = 6,
                    lastActiveTimestamp = System.currentTimeMillis(),
                    totalFocusMins = 325,
                    isShieldActive = false,
                    hasCompletedOnboarding = false, // Show onboarding first!
                    dailyScreenTimeLimitMins = 120, // Default 120 mins screen limit
                    alertsEnabled = true
                )
            )

            // 2. Send default Blocked Apps with simulated usage time
            val defaultApps = listOf(
                BlockedApp("com.instagram.android", "Instagram", "Social", 52, false),
                BlockedApp("com.zhiliaoapp.musically", "TikTok", "Social", 74, true),
                BlockedApp("com.google.android.youtube", "YouTube", "Entertainment", 45, false),
                BlockedApp("com.twitter.android", "X / Twitter", "Social", 28, false),
                BlockedApp("com.facebook.katana", "Facebook", "Social", 35, false),
                BlockedApp("com.slack", "Slack", "Productive", 15, false),
                BlockedApp("com.microsoft.teams", "Teams", "Productive", 22, false),
                BlockedApp("com.supercell.clashofclans", "Clash of Clans", "Gaming", 40, true),
                BlockedApp("com.netflix.mediaclient", "Netflix", "Entertainment", 60, false)
            )
            dao.insertApps(defaultApps)

            // 3. Send default Reward Store items
            val defaultRewards = listOf(
                RewardItem("sound_rain", "Rain Cabin", "Relaxing deep-woods rain shower loop.", 200, "SOUND_SCAPE", false, "ic_rain"),
                RewardItem("sound_fire", "Campfire Spark", "Warm hearth crackling audio pattern.", 300, "SOUND_SCAPE", false, "ic_fire"),
                RewardItem("sound_synth", "Cyber Neon Lofi", "Spacey cyberpunk synth beats for taskflow.", 400, "SOUND_SCAPE", false, "ic_music"),
                RewardItem("badge_pioneer", "Deep Work Pioneer", "Earned 200+ focus points.", 100, "BADGE", true, "ic_star"),
                RewardItem("badge_detox", "Social Detox Master", "Completed a blocks-only 60m session.", 350, "BADGE", false, "ic_shield"),
                RewardItem("badge_god_mode", "Unstoppable", "Held focus through consecutivePomodoros.", 500, "BADGE", false, "ic_flash")
            )
            dao.insertRewards(defaultRewards)

            // 4. Send historic sessions log (for rendering beautiful stats right away)
            dao.insertSession(FocusSessionLog(timestamp = System.currentTimeMillis() - 86400000 * 4, durationMinutes = 45, label = "Strategic Design", pointsEarned = 150))
            dao.insertSession(FocusSessionLog(timestamp = System.currentTimeMillis() - 86400000 * 3, durationMinutes = 25, label = "UI Refactoring", pointsEarned = 100))
            dao.insertSession(FocusSessionLog(timestamp = System.currentTimeMillis() - 86400000 * 2, durationMinutes = 60, label = "Pomodoro Sweep", pointsEarned = 250))
            dao.insertSession(FocusSessionLog(timestamp = System.currentTimeMillis() - 86400000 * 1, durationMinutes = 50, label = "Detox Session", pointsEarned = 200))
        }
    }
}
