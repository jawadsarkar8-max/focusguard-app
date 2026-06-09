package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.example.data.FocusDatabase
import com.example.data.FocusRepository
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Thread-safe SQLite Room Layer
        val database = FocusDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = FocusRepository(database.focusDao())

        // 2. Instantiate state ViewModel
        val viewModel: FocusViewModel by viewModels {
            FocusViewModelFactory(repository)
        }

        setContent {
            MyApplicationTheme {
                FocusGuardApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusGuardApp(viewModel: FocusViewModel) {
    // Collect active flows as Lifecycle-aware Compose State
    val userStats by viewModel.userStats.collectAsStateWithLifecycle()
    val blockedApps by viewModel.blockedApps.collectAsStateWithLifecycle()
    val sessions by viewModel.sessions.collectAsStateWithLifecycle()
    val rewards by viewModel.rewards.collectAsStateWithLifecycle()

    var activeTab by remember { mutableStateOf(FocusTab.DASHBOARD) }

    GlassmorphicScreen(modifier = Modifier.fillMaxSize()) {
        if (!userStats.hasCompletedOnboarding) {
            FocusOnboardingScreen(
                stats = userStats,
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent, // transparent background lets radial glow blobs shine!
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color(0xFF002020)
                        ),
                        title = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Branding Label
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Security,
                                        contentDescription = null,
                                        tint = Color(0xFF006A6A),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "FocusGuard",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 20.sp,
                                            letterSpacing = 0.5.sp
                                        )
                                    )
                                }

                                // Top bar status meters (points, fire streak!)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(end = 12.dp)
                                ) {
                                    // Points Pill - Gold Accent
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .border(BorderStroke(1.dp, Color(0xFFF0F4F8)), RoundedCornerShape(16.dp))
                                            .background(Color(0xE6FFFFFF), RoundedCornerShape(16.dp))
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.MonetizationOn,
                                            contentDescription = null,
                                            tint = Color(0xFFD67D00),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            "${userStats.points}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFFD67D00)
                                        )
                                    }

                                    // Streaks Pill - Crimson Accent
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .border(BorderStroke(1.dp, Color(0xFFFDE7E9)), RoundedCornerShape(16.dp))
                                            .background(Color(0xE6FDE7E9), RoundedCornerShape(16.dp))
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            "🔥 ${userStats.streakDays}",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color(0xFFBA1A1A)
                                        )
                                    }
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = Color.White.copy(alpha = 0.82f), // Frosted glass navigation dock!
                        modifier = Modifier
                            .border(BorderStroke(1.dp, Color(0x1A006A6A)), RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        // Generate Bottom Navigation Slots
                        FocusTab.values().forEach { tab ->
                            NavigationBarItem(
                                selected = activeTab == tab,
                                onClick = { activeTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        tab.title,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF006A6A),
                                    selectedTextColor = Color(0xFF006A6A),
                                    indicatorColor = Color(0xFFCCE8E7),
                                    unselectedIconColor = Color(0xFF3F4948),
                                    unselectedTextColor = Color(0xFF3F4948)
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            if (targetState.ordinal > initialState.ordinal) {
                                (slideInHorizontally { width -> width / 3 } + fadeIn(animationSpec = tween(200)))
                                    .togetherWith(slideOutHorizontally { width -> -width / 3 } + fadeOut(animationSpec = tween(200)))
                            } else {
                                (slideInHorizontally { width -> -width / 3 } + fadeIn(animationSpec = tween(200)))
                                    .togetherWith(slideOutHorizontally { width -> width / 3 } + fadeOut(animationSpec = tween(200)))
                            }
                        },
                        label = "ScreenSwitch"
                    ) { targetState ->
                        when (targetState) {
                            FocusTab.DASHBOARD -> FocusDashboardScreen(
                                stats = userStats,
                                apps = blockedApps,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            FocusTab.TIMER -> FocusTimerScreen(
                                stats = userStats,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            FocusTab.SHIELD -> FocusShieldScreen(
                                stats = userStats,
                                apps = blockedApps,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            FocusTab.REWARDS -> FocusRewardsScreen(
                                stats = userStats,
                                rewards = rewards,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                            FocusTab.REPORTS -> FocusReportsScreen(
                                stats = userStats,
                                sessions = sessions,
                                apps = blockedApps,
                                modifier = Modifier.fillMaxSize()
                            )
                            FocusTab.SETTINGS -> FocusSettingsScreen(
                                stats = userStats,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}
