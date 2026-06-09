package com.example.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class FocusViewModel(private val repository: FocusRepository) : ViewModel() {

    // Database state flows mapped to StateHolders
    val userStats: StateFlow<UserStats> = repository.userStatsFlow
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserStats()
        )

    val sessions: StateFlow<List<FocusSessionLog>> = repository.sessionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val blockedApps: StateFlow<List<BlockedApp>> = repository.blockedAppsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val rewards: StateFlow<List<RewardItem>> = repository.rewardsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Interactive Pomodoro Timer States
    var timerDurationTotalSeconds by mutableStateOf(25 * 60) // Default 25 min
        private set
    var secondsRemaining by mutableStateOf(25 * 60)
        private set
    var isTimerRunning by mutableStateOf(false)
        private set
    var isBreakPeriod by mutableStateOf(false)
        private set
    var currentTimerLabel by mutableStateOf("Core Study Focus")
        private set

    // Selected labels/categories
    val focusCategories = listOf("Deep Work", "Tech Detox", "Study Blast", "Productive Coding", "Creative Writing", "Quiet Reading")
    var selectedCategoryIndex by mutableStateOf(0)
    var customLabelInput by mutableStateOf("")

    private var timerJob: Job? = null

    init {
        // Trigger initial simulation ticks if database apps are empty to avoid race states
        // In most cases databaseCallback handles it, but safety backups are good.
        viewModelScope.launch {
            // Monitor shield status
            userStats.collect { stats ->
                // When shield state changes, we can dynamically mock the app-blocking shield activity
            }
        }
    }

    // Set and reset Pomodoro duration presets
    fun setTimerPreset(minutes: Int, isBreak: Boolean = false, label: String = "Sprint") {
        pauseTimer()
        isBreakPeriod = isBreak
        timerDurationTotalSeconds = minutes * 60
        secondsRemaining = minutes * 60
        currentTimerLabel = if (isBreak) "Rest & Rehydrate" else label
    }

    fun startTimer() {
        if (isTimerRunning) return
        isTimerRunning = true
        timerJob = viewModelScope.launch {
            while (secondsRemaining > 0 && isTimerRunning) {
                delay(1000L)
                secondsRemaining--
            }
            if (secondsRemaining == 0) {
                completeTimerPeriod()
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning = false
        timerJob?.cancel()
        timerJob = null
    }

    fun resetTimer() {
        pauseTimer()
        secondsRemaining = timerDurationTotalSeconds
    }

    private fun completeTimerPeriod() {
        pauseTimer()
        viewModelScope.launch {
            if (!isBreakPeriod) {
                // Focus session completed! Calculate reward
                val durationMins = timerDurationTotalSeconds / 60
                val labelText = if (customLabelInput.trim().isNotEmpty()) {
                    customLabelInput.trim()
                } else {
                    focusCategories[selectedCategoryIndex]
                }
                
                // 10 XP points per 5 minutes of focused work
                val pointsReward = (durationMins / 5).coerceAtLeast(1) * 10 
                repository.finishFocusSession(durationMins, labelText, pointsReward)

                // Prompt user with short break automatically
                setTimerPreset(5, isBreak = true, label = "Rest & Rehydrate")
            } else {
                // Break period finished! Swap back to workstation focus
                setTimerPreset(25, isBreak = false, label = focusCategories[selectedCategoryIndex])
            }
        }
    }

    // Shield Controls
    fun toggleFocusShield() {
        viewModelScope.launch {
            val nextState = !userStats.value.isShieldActive
            repository.setShieldActive(nextState)
        }
    }

    fun toggleAppBlocked(packageName: String, isBlocked: Boolean) {
        viewModelScope.launch {
            repository.updateAppBlockState(packageName, isBlocked)
        }
    }

    // Store Redemptions
    fun redeemReward(reward: RewardItem) {
        if (reward.isUnlocked || userStats.value.points < reward.costPoints) return
        viewModelScope.launch {
            repository.unlockReward(reward.id, reward.costPoints)
        }
    }

    // Simulator panel: Allow users to mock adding random screen time or modifying app metrics to play around!
    fun simulateAppUsage(packageName: String, addMinutes: Int) {
        viewModelScope.launch {
            val apps = blockedApps.value
            val target = apps.find { it.packageName == packageName }
            if (target != null) {
                val updatedApp = target.copy(usageMinsToday = (target.usageMinsToday + addMinutes).coerceAtLeast(0))
                repository.insertApps(listOf(updatedApp))
            }
        }
    }

    // Onboarding and User Settings Controls
    fun setCompletedOnboarding(completed: Boolean) {
        viewModelScope.launch {
            val stats = userStats.value
            repository.saveUserStats(stats.copy(hasCompletedOnboarding = completed))
        }
    }

    fun updateScreenTimeLimit(minutes: Int) {
        viewModelScope.launch {
            val stats = userStats.value
            repository.saveUserStats(stats.copy(dailyScreenTimeLimitMins = minutes))
        }
    }

    fun toggleAlerts() {
        viewModelScope.launch {
            val stats = userStats.value
            repository.saveUserStats(stats.copy(alertsEnabled = !stats.alertsEnabled))
        }
    }

    fun factoryResetData() {
        viewModelScope.launch {
            val stats = userStats.value.copy(
                points = 1500,
                streakDays = 5,
                totalFocusMins = 180,
                isShieldActive = false,
                hasCompletedOnboarding = false,
                dailyScreenTimeLimitMins = 120,
                alertsEnabled = true
            )
            repository.saveUserStats(stats)
        }
    }
}

class FocusViewModelFactory(private val repository: FocusRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FocusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FocusViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
