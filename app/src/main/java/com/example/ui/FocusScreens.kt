package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.composed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BlockedApp
import com.example.data.FocusSessionLog
import com.example.data.RewardItem
import com.example.data.UserStats
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// --- Professional Polish Color Palette Variables ---
val ScreenBg = Color(0xFFF7F9FC)
val CardBg = Color(0xFFFFFFFF)
val GlowGreen = Color(0xFF00695C) // Deep Emerald/Teal
val GlowCrimson = Color(0xFFBA1A1A) // High Alert Red
val GlowTeal = Color(0xFF006A6A) // Deep Focus Teal Accent
val GlowAmber = Color(0xFFD67D00) // Quality Gold
val SoftGray = Color(0xFF3F4948) // Medium Slate Gray
val MutedGray = Color(0xFF707978) // Fine description text gray
val DarkSlate = Color(0xFF191C1C) // Primary typography color

// --- Translucent Glassmorphism Palette ---
val GlassCardBg = Color(0xD6FFFFFF) // Frost white glass translucent surface
val GlassBorderColor = Color(0x2E006A6A) // Semi-transparent subtle neon border glow

// --- Spring Bounce Click Micro-interaction ---
@Composable
fun Modifier.bounceClick(onClick: () -> Unit): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "BounceEffect"
    )
    this
        .scale(scale)
        .clickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            onClick = onClick
        )
}

// --- Custom Glow-Mesh Background container ---
@Composable
fun GlassmorphicScreen(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF4F7FB))
            .drawBehind {
                // Top-right soft orange/amber glowing blob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1BFFB74D), Color.Transparent),
                        center = Offset(size.width * 0.9f, size.height * 0.15f),
                        radius = size.minDimension * 0.8f
                    )
                )
                // Center-left emerald glowing blob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x144DB6AC), Color.Transparent),
                        center = Offset(size.width * -0.1f, size.height * 0.5f),
                        radius = size.minDimension * 0.9f
                    )
                )
                // Bottom-right deep focus teal blob
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x1E008080), Color.Transparent),
                        center = Offset(size.width * 0.85f, size.height * 0.85f),
                        radius = size.minDimension * 0.8f
                    )
                )
            }
    ) {
        content()
    }
}

// --- Dynamic Empty State Widget ---
@Composable
fun EmptyStateWidget(
    title: String,
    description: String,
    icon: ImageVector,
    iconColor: Color = GlowTeal,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        colors = CardDefaults.cardColors(containerColor = GlassCardBg),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, GlassBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(iconColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.2.sp
                ),
                color = DarkSlate,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = SoftGray,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            if (actionText != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onActionClick,
                    colors = ButtonDefaults.buttonColors(containerColor = iconColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(44.dp)
                ) {
                    Text(text = actionText, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

// --- Segmented Tab definitions ---
enum class FocusTab(val title: String, val icon: ImageVector) {
    DASHBOARD("Dashboard", Icons.Default.Assessment),
    TIMER("Timer", Icons.Default.HourglassEmpty),
    SHIELD("Shield", Icons.Default.Shield),
    REWARDS("Rewards", Icons.Default.EmojiEvents),
    REPORTS("Reports", Icons.Default.Timeline),
    SETTINGS("Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FocusDashboardScreen(
    stats: UserStats,
    apps: List<BlockedApp>,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    var interceptedApp by remember { mutableStateOf<BlockedApp?>(null) }
    var showAppLaunchOverlay by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen Time Header Banner
            item {
                ScreenTimeWidget(apps = apps)
            }

            // Quick Stats Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = GlowGreen)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Active Shields", style = MaterialTheme.typography.labelMedium, color = MutedGray)
                            Text(
                                if (stats.isShieldActive) "ENABLED" else "DISABLED",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (stats.isShieldActive) GlowGreen else SoftGray
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = CardBg),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.HourglassFull, contentDescription = null, tint = GlowTeal)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Work Sessions", style = MaterialTheme.typography.labelMedium, color = MutedGray)
                            Text(
                                "Locked-In",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = GlowTeal
                            )
                        }
                    }
                }
            }

            // Category Distribution Chart
            item {
                CategoryDistributionWidget(apps = apps)
            }

            // Section: Tracked Applications List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Device App Overlord",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                        color = DarkSlate
                    )
                    Text(
                        "Tap to Open (Mock)",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGray
                    )
                }
            }

            items(apps, key = { it.packageName }) { app ->
                AppTrackItem(
                    app = app,
                    isGlobalShieldActive = stats.isShieldActive,
                    onBlockToggle = { isChecked ->
                        viewModel.toggleAppBlocked(app.packageName, isChecked)
                    },
                    onLaunchSimulator = {
                        interceptedApp = app
                        showAppLaunchOverlay = true
                    },
                    onSimulateUsage = {
                        viewModel.simulateAppUsage(app.packageName, 15)
                    }
                )
            }
        }

        // Animated App Intercept Overlay (Opal-style blocker blockout)
        if (showAppLaunchOverlay && interceptedApp != null) {
            val app = interceptedApp!!
            val isActuallyShielded = stats.isShieldActive && app.isCurrentlyBlocked

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { /* Block taps behind */ }
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (isActuallyShielded) {
                        // Shield Block UI
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .drawBehind {
                                    drawCircle(
                                        color = GlowCrimson.copy(alpha = 0.15f),
                                        radius = size.minDimension / 1.5f
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Shield,
                                contentDescription = null,
                                tint = GlowCrimson,
                                modifier = Modifier.size(72.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            "ACCESS DENIED",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = GlowCrimson,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "FocusGuard Shield is currently ACTIVE.",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "You have blocked ${app.appName} to preserve your cognitive focus.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        
                        Text(
                            "💡 Tip: Tap \"Break Period\" in the Timer tab to lift shields.",
                            style = MaterialTheme.typography.labelSmall,
                            color = GlowAmber,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 24.dp)
                        )

                        Button(
                            onClick = { showAppLaunchOverlay = false },
                            colors = ButtonDefaults.buttonColors(containerColor = GlowCrimson)
                        ) {
                            Text("Return to Guard", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        // Success launch UI (mocked system redirection)
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .drawBehind {
                                    drawCircle(
                                        color = GlowGreen.copy(alpha = 0.15f),
                                        radius = size.minDimension / 1.5f
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.Launch,
                                contentDescription = null,
                                tint = GlowGreen,
                                modifier = Modifier.size(72.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            "LAUNCHING APP",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = GlowGreen,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Redirecting to ${app.appName}...",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            "This application compiles as unblocked since your master Focus Shield is off or app is cleared.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SoftGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                        )
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = { showAppLaunchOverlay = false },
                            colors = ButtonDefaults.buttonColors(containerColor = GlowGreen),
                            modifier = Modifier.bounceClick { showAppLaunchOverlay = false }
                        ) {
                            Text("Close Simulator", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- Screen Time Ring Indicator Widget ---
@Composable
fun ScreenTimeWidget(apps: List<BlockedApp>) {
    val totalMins = apps.sumOf { it.usageMinsToday }
    val distMins = apps.filter { it.category == "Social" || it.category == "Entertainment" || it.category == "Gaming" }
                       .sumOf { it.usageMinsToday }
    val prodMins = apps.filter { it.category == "Productive" }.sumOf { it.usageMinsToday }

    val totalHours = totalMins / 60
    val totalRemainingMins = totalMins % 60

    val distractionRatio = if (totalMins > 0) distMins.toFloat() / totalMins else 0f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1.2f)) {
                Text("TODAY'S SCREEN TIME", style = MaterialTheme.typography.labelMedium, color = SoftGray, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        "${totalHours}h",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 42.sp),
                        color = DarkSlate
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "${totalRemainingMins}m",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = DarkSlate,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(GlowCrimson)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Distracting: ${distMins}m",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(GlowGreen)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Productive: ${prodMins}m",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedGray
                    )
                }
            }

            // Custom Donut Canvas Indicator
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .weight(0.8f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(90.dp)) {
                    val strokeWidth = 12.dp.toPx()
                    // Background Ring (Light Theme)
                    drawArc(
                        color = Color(0xFFEFF1F1),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth)
                    )
                    // Productive Arc (Teal/Emerald base)
                    drawArc(
                        color = GlowGreen,
                        startAngle = -90f,
                        sweepAngle = 360f * (1f - distractionRatio),
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    // Distraction Arc (Amber/Red overlay)
                    drawArc(
                        color = GlowCrimson,
                        startAngle = -90f + (360f * (1f - distractionRatio)),
                        sweepAngle = 360f * distractionRatio,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${(distractionRatio * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = GlowCrimson
                    )
                    Text(
                        "Distraction",
                        style = MaterialTheme.typography.labelSmall,
                        color = SoftGray,
                        fontSize = 8.sp
                    )
                }
            }
        }
    }
}

// --- Segmented Category Distribution Bar ---
@Composable
fun CategoryDistributionWidget(apps: List<BlockedApp>) {
    val socialMins = apps.filter { it.category == "Social" }.sumOf { it.usageMinsToday }
    val entertainmentMins = apps.filter { it.category == "Entertainment" }.sumOf { it.usageMinsToday }
    val gamingMins = apps.filter { it.category == "Gaming" }.sumOf { it.usageMinsToday }
    val productiveMins = apps.filter { it.category == "Productive" }.sumOf { it.usageMinsToday }
    
    val total = (socialMins + entertainmentMins + gamingMins + productiveMins).toFloat()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("SCREEN CATEGORY WEIGHTS", style = MaterialTheme.typography.labelSmall, color = SoftGray, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(12.dp))
            
            // Render beautiful multi-segment linear bar
            if (total > 0f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                ) {
                    val socialWeight = socialMins / total
                    val entWeight = entertainmentMins / total
                    val gameWeight = gamingMins / total
                    val prodWeight = productiveMins / total

                    if (socialWeight > 0) Row(modifier = Modifier.weight(socialWeight).fillMaxHeight().background(Color(0xFFFF5252))) {}
                    if (entWeight > 0) Row(modifier = Modifier.weight(entWeight).fillMaxHeight().background(GlowAmber)) {}
                    if (gameWeight > 0) Row(modifier = Modifier.weight(gameWeight).fillMaxHeight().background(Color(0xFFE040FB))) {}
                    if (prodWeight > 0) Row(modifier = Modifier.weight(prodWeight).fillMaxHeight().background(GlowGreen)) {}
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFEFF1F1))
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Categorized Legends Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CategoryLabel(name = "Social", color = Color(0xFFFF5252), mins = socialMins)
                CategoryLabel(name = "Entertain", color = GlowAmber, mins = entertainmentMins)
                CategoryLabel(name = "Gaming", color = Color(0xFFE040FB), mins = gamingMins)
                CategoryLabel(name = "Productive", color = GlowGreen, mins = productiveMins)
            }
        }
    }
}

@Composable
fun CategoryLabel(name: String, color: Color, mins: Int) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(color))
            Spacer(modifier = Modifier.width(4.dp))
            Text(name, style = MaterialTheme.typography.bodySmall, color = DarkSlate)
        }
        Text("${mins}m", style = MaterialTheme.typography.labelSmall, color = MutedGray, modifier = Modifier.padding(start = 12.dp))
    }
}

// --- List Items for Tracked Apps ---
@Composable
fun AppTrackItem(
    app: BlockedApp,
    isGlobalShieldActive: Boolean,
    onBlockToggle: (Boolean) -> Unit,
    onLaunchSimulator: () -> Unit,
    onSimulateUsage: () -> Unit
) {
    val isAppCurrentlyBlocked = isGlobalShieldActive && app.isCurrentlyBlocked

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isAppCurrentlyBlocked) Color(0xFFFDE7E9) else CardBg
        ),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (isAppCurrentlyBlocked) Color(0xFFF9D0D4) else Color(0xFFE1E3E3)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).bounceClick { onLaunchSimulator() }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        app.appName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isAppCurrentlyBlocked) GlowCrimson else DarkSlate
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFEFF1F1))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            app.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedGray,
                            fontSize = 8.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.HourglassEmpty,
                        contentDescription = null,
                        tint = MutedGray,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "Elapsed: ${app.usageMinsToday} mins",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    // Simulator Plus clicker
                    Text(
                        "+15m",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GlowTeal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(GlowTeal.copy(alpha = 0.1f))
                            .bounceClick { onSimulateUsage() }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Right Actions: Block toggle, Locked indicator, Launch clicker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalIconButton(
                    onClick = { onLaunchSimulator() },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isAppCurrentlyBlocked) GlowCrimson.copy(alpha = 0.12f) else Color(0xFFEFF1F1)
                    ),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        if (isAppCurrentlyBlocked) Icons.Default.Lock else Icons.Default.Launch,
                        contentDescription = "Simulate Launch",
                        tint = if (isAppCurrentlyBlocked) GlowCrimson else DarkSlate,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // App-Specific Shield Toggle Button
                Switch(
                    checked = app.isCurrentlyBlocked,
                    onCheckedChange = onBlockToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = GlowCrimson,
                        checkedTrackColor = GlowCrimson.copy(alpha = 0.3f),
                        uncheckedThumbColor = MutedGray,
                        uncheckedTrackColor = Color(0xFFEFF1F1)
                    ),
                    modifier = Modifier.scale(0.8f)
                )
            }
        }
    }
}


// ==========================================
// --- SECTION 2: POMODORO TIMER SCREEN ---
// ==========================================

@Composable
fun FocusTimerScreen(
    stats: UserStats,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val totalSecs = viewModel.timerDurationTotalSeconds
    val remSecs = viewModel.secondsRemaining
    val ratio = if (totalSecs > 0) remSecs.toFloat() / totalSecs else 0f

    val minPart = remSecs / 60
    val secPart = remSecs % 60
    val displayTimeString = String.format("%02d:%02d", minPart, secPart)

    // Pulsing circle animation when timer is running
    val infiniteTransition = rememberInfiniteTransition(label = "Radar")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (viewModel.isTimerRunning) 1.08f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseScale"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Label Section
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (viewModel.isBreakPeriod) GlowGreen.copy(alpha = 0.12f) else GlowTeal.copy(alpha = 0.12f))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (viewModel.isBreakPeriod) "🌸 RECOVERY BREAK" else "🔥 ACTIVE WORK SPRINT",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (viewModel.isBreakPeriod) GlowGreen else GlowTeal
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = viewModel.currentTimerLabel,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = DarkSlate
            )
        }
 
        // Circular Timer Visual Canvas
        Box(
            modifier = Modifier
                .size(240.dp)
                .scale(pulseScale),
            contentAlignment = Alignment.Center
        ) {
            // Ambient glowing background rings
            Canvas(modifier = Modifier.size(220.dp)) {
                val baseStrokeWidth = 12.dp.toPx()
                // Off-state static ring
                drawCircle(
                    color = Color(0xFFEFF1F1),
                    radius = size.minDimension / 2f,
                    style = Stroke(width = baseStrokeWidth)
                )
                // Active countdown arc
                val currentThemeColor = if (viewModel.isBreakPeriod) GlowGreen else GlowTeal
                drawArc(
                    color = currentThemeColor,
                    startAngle = -90f,
                    sweepAngle = 360f * ratio,
                    useCenter = false,
                    style = Stroke(width = baseStrokeWidth, cap = StrokeCap.Round)
                )
            }
 
            // Inside content: countdown numeric representation
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = displayTimeString,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    ),
                    color = DarkSlate
                )
                Text(
                    text = "${(ratio * 100).toInt()}% remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGray
                )
            }
        }
 
        // Timer controller buttons (Start / Pause / Reset)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(vertical = 8.dp)
        ) {
            Button(
                onClick = {
                    if (viewModel.isTimerRunning) viewModel.pauseTimer() else viewModel.startTimer()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewModel.isTimerRunning) GlowAmber else GlowTeal
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (viewModel.isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (viewModel.isTimerRunning) "Pause Block" else "Begin Session",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                }
            }
 
            FilledTonalButton(
                onClick = { viewModel.resetTimer() },
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(0xFFEFF1F1),
                    contentColor = DarkSlate
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset")
            }
        }
 
        // Presets Selectors Grid
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "PRESET TIME SLOTS",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGray,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimerPresetItem(
                        label = "25m Sprint",
                        activeMins = 25,
                        isSelected = viewModel.timerDurationTotalSeconds == 25 * 60,
                        onClick = {
                            val activeLabel = viewModel.focusCategories[viewModel.selectedCategoryIndex]
                            viewModel.setTimerPreset(25, isBreak = false, label = activeLabel)
                        }
                    )
                    TimerPresetItem(
                        label = "45m Deep",
                        activeMins = 45,
                        isSelected = viewModel.timerDurationTotalSeconds == 45 * 60,
                        onClick = {
                            val activeLabel = viewModel.focusCategories[viewModel.selectedCategoryIndex]
                            viewModel.setTimerPreset(45, isBreak = false, label = activeLabel)
                        }
                    )
                    TimerPresetItem(
                        label = "10m Break",
                        activeMins = 10,
                        isSelected = viewModel.timerDurationTotalSeconds == 10 * 60,
                        onClick = {
                            viewModel.setTimerPreset(10, isBreak = true, label = "Recover & Stretch")
                        }
                    )
                }
            }
        }

        // Category Tag Selection & Custom Label
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "CHOOSE COGNITIVE WORKSPACE",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGray,
                    letterSpacing = 1.sp
                )

                // LazyRow of categories
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(viewModel.focusCategories.size) { index ->
                        val cat = viewModel.focusCategories[index]
                        val isSelected = viewModel.selectedCategoryIndex == index
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) GlowTeal else Color(0xFFEFF1F1))
                                .bounceClick {
                                    viewModel.selectedCategoryIndex = index
                                    viewModel.setTimerPreset(
                                        viewModel.timerDurationTotalSeconds / 60,
                                        isBreak = false,
                                        label = cat
                                    )
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                cat,
                                color = if (isSelected) Color.White else DarkSlate,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                // Custom Label Text Field
                OutlinedTextField(
                    value = viewModel.customLabelInput,
                    onValueChange = { viewModel.customLabelInput = it },
                    label = { Text("Or Type Bespoke Mission Label...", color = SoftGray) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GlowTeal,
                        unfocusedBorderColor = Color(0xFFE1E3E3),
                        focusedLabelColor = GlowTeal,
                        unfocusedLabelColor = SoftGray,
                        focusedTextColor = DarkSlate,
                        unfocusedTextColor = DarkSlate
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun RowScope.TimerPresetItem(
    label: String,
    activeMins: Int,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isSelected) GlowTeal.copy(alpha = 0.15f) else Color(0xFFEFF1F1))
            .border(
                width = 1.dp,
                color = if (isSelected) GlowTeal else Color(0xFFE1E3E3),
                shape = RoundedCornerShape(12.dp)
            )
            .bounceClick { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = if (isSelected) GlowTeal else DarkSlate
            )
            Text(
                "${activeMins} min",
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) GlowTeal else MutedGray
            )
        }
    }
}

// ==========================================
// --- SECTION 3: APP BLOCKING SHIELD SCREEN ---
// ==========================================

@Composable
fun FocusShieldScreen(
    stats: UserStats,
    apps: List<BlockedApp>,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    val totalBlockedCount = apps.count { it.isCurrentlyBlocked }

    // Pulsing shield animation Spec
    val infiniteTransition = rememberInfiniteTransition(label = "ShieldPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Explanatory Tag
        Text(
            "DISTRACTION OBLITERATOR",
            style = MaterialTheme.typography.labelSmall,
            color = GlowCrimson,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        // Floating Kinetic Master Shield Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(
                width = 1.dp,
                color = if (stats.isShieldActive) GlowGreen.copy(alpha = 0.5f) else Color(0xFFE1E3E3)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Clicking custom Shield Graphic to Toggle
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .bounceClick { viewModel.toggleFocusShield() },
                    contentAlignment = Alignment.Center
                ) {
                    // Pulsing Ring under shield
                    if (stats.isShieldActive) {
                        Box(
                            modifier = Modifier
                                .size(130.dp)
                                .drawBehind {
                                    drawCircle(
                                        color = GlowGreen.copy(alpha = pulseAlpha * 0.15f),
                                        radius = size.minDimension / 2f
                                    )
                                }
                        )
                    }

                    // Solid Core Circle
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(if (stats.isShieldActive) GlowGreen else Color(0xFFEFF1F1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (stats.isShieldActive) Icons.Default.Shield else Icons.Default.Shield,
                            contentDescription = "Shield State",
                            tint = if (stats.isShieldActive) Color.White else SoftGray,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (stats.isShieldActive) "MASTER SHIELD: ON" else "MASTER SHIELD: OFF",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                    color = if (stats.isShieldActive) GlowGreen else DarkSlate
                )

                Text(
                    text = if (stats.isShieldActive) {
                        "Blocking $totalBlockedCount apps completely across this device right now."
                    } else {
                        "Idle. Distracting apps are currently free and fully unblocked."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SoftGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                Button(
                    onClick = { viewModel.toggleFocusShield() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (stats.isShieldActive) GlowCrimson else GlowGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        if (stats.isShieldActive) "DEACTIVATE EXCLUSION SHIELD" else "ACTIVATE EXCLUSION SHIELD",
                        fontWeight = FontWeight.Bold,
                        color = if (stats.isShieldActive) Color.White else Color.Black
                    )
                }
            }
        }

        // Active Preset Profiles
        Text(
            "PRESET INTERCEPT PROFILES",
            style = MaterialTheme.typography.labelSmall,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileCard(
                title = "Study Blackout",
                desc = "Locks and shrouds TikTok and Instagram.",
                activeText = "2 active",
                color = GlowTeal,
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.toggleAppBlocked("com.instagram.android", true)
                    viewModel.toggleAppBlocked("com.zhiliaoapp.musically", true)
                    viewModel.toggleAppBlocked("com.google.android.youtube", false)
                }
            )

            ProfileCard(
                title = "Total Social Det",
                desc = "Kills YouTube, Netflix, & X completely.",
                activeText = "4 active",
                color = GlowAmber,
                modifier = Modifier.weight(1f),
                onClick = {
                    viewModel.toggleAppBlocked("com.instagram.android", true)
                    viewModel.toggleAppBlocked("com.zhiliaoapp.musically", true)
                    viewModel.toggleAppBlocked("com.google.android.youtube", true)
                    viewModel.toggleAppBlocked("com.twitter.android", true)
                }
            )
        }

        // Checklist statistics info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Info, contentDescription = null, tint = GlowTeal)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Opal-Inspired Filter Guard",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = DarkSlate
                    )
                    Text(
                        "Flag apps toggled on this screen to create your absolute focus environment constraint.",
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGray
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileCard(
    title: String,
    desc: String,
    activeText: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.bounceClick { onClick() },
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(activeText, style = MaterialTheme.typography.labelSmall, color = color, fontSize = 9.sp)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DarkSlate)
            Spacer(modifier = Modifier.height(4.dp))
            Text(desc, style = MaterialTheme.typography.bodySmall, color = SoftGray, maxLines = 3, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ==========================================
// --- SECTION 4: GAMIFICATION & REWARDS SHOP ---
// ==========================================

@Composable
fun FocusRewardsScreen(
    stats: UserStats,
    rewards: List<RewardItem>,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    var selectedPlayingSound by remember { mutableStateOf<RewardItem?>(null) }
    var isSoundPlaying by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Streak Banner Card with glowing fire effect
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE7E9)), // Slight heat-colored card
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFF9D0D4))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = "Fire Streak",
                                tint = GlowAmber,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "FIRE FOCUS STREAK",
                                style = MaterialTheme.typography.labelSmall,
                                color = GlowAmber,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${stats.streakDays} Days Consistently Clear!",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = Color(0xFF3F0006)
                        )
                        Text(
                            "Focus daily to maintain multiplier streaks or buy skips in store below.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SoftGray
                        )
                    }
                }
            }
        }

        // XP Progress Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = CardBg),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFE1E3E3))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("XP WALLET LEVEL STATUS", style = MaterialTheme.typography.labelSmall, color = SoftGray)
                            Text(
                                "Guardian Level 4",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = DarkSlate
                            )
                        }
                        // Wallet Point badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlowAmber.copy(alpha = 0.15f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.MonetizationOn, contentDescription = null, tint = GlowAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    "${stats.points} XP",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = GlowAmber
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val levelLower = 2000f
                    val levelUpper = 3000f
                    val progress = ((stats.points - levelLower) / (levelUpper - levelLower)).coerceIn(0f, 1f)

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = GlowAmber,
                        trackColor = Color(0xFFEFF1F1)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${stats.points} XP Total", style = MaterialTheme.typography.bodySmall, color = SoftGray)
                        Text("3,000 XP (Level 5)", style = MaterialTheme.typography.bodySmall, color = SoftGray)
                    }
                }
            }
        }

        // Store Ambient Music Soundscape Controller
        if (selectedPlayingSound != null) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFD0BCFF))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("FOCUS AUDIO AMBIENCE (SIMULATED)", style = MaterialTheme.typography.labelSmall, color = Color(0xFF21005D))
                            Text(
                                selectedPlayingSound!!.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF21005D)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Animated equalizer simulation widget
                            if (isSoundPlaying) {
                                Row(
                                    modifier = Modifier.height(20.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    val bars = remember { List(4) { Animatable(3f) } }
                                    bars.forEachIndexed { idx, bar ->
                                        LaunchedEffect(isSoundPlaying) {
                                            while (isSoundPlaying) {
                                                bar.animateTo(
                                                    targetValue = (12..24).random().toFloat(),
                                                    animationSpec = tween((300..600).random(), easing = FastOutLinearInEasing)
                                                )
                                                bar.animateTo(
                                                    targetValue = 2f,
                                                    animationSpec = tween((300..600).random(), easing = LinearEasing)
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(3.dp)
                                                .height(bar.value.dp)
                                                .background(Color(0xFF21005D))
                                        )
                                    }
                                }
                            }

                            Button(
                                onClick = { isSoundPlaying = !isSoundPlaying },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF21005D))
                            ) {
                                Icon(
                                    imageVector = if (isSoundPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSoundPlaying) "Pause Sound" else "Play Sound", color = Color.White)
                            }
                        }
                    }
                }
            }
        }

        // Store & Unlocks Grid Headers
        item {
            Text(
                "FOCUS POINTS STORE",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = DarkSlate,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // List Rewards Cards
        val unlockedRewards = rewards.filter { it.isUnlocked }
        val lockedRewards = rewards.filter { !it.isUnlocked }

        item {
            Text("Unlocked Ambience & Badges", style = MaterialTheme.typography.labelSmall, color = SoftGray)
        }

        if (unlockedRewards.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No rewards unlocked yet. Save points and click items below!", style = MaterialTheme.typography.bodyMedium, color = SoftGray)
                }
            }
        } else {
            items(unlockedRewards, key = { it.id }) { reward ->
                RewardStoreItemRow(
                    reward = reward,
                    userPoints = stats.points,
                    onInteract = {
                        if (reward.type == "SOUND_SCAPE") {
                            selectedPlayingSound = reward
                            isSoundPlaying = true
                        }
                    }
                )
            }
        }

        item {
            Text("Locked Store Inventory", style = MaterialTheme.typography.labelSmall, color = SoftGray)
        }

        items(lockedRewards, key = { it.id }) { reward ->
            RewardStoreItemRow(
                reward = reward,
                userPoints = stats.points,
                onInteract = {
                    viewModel.redeemReward(reward)
                }
            )
        }
    }
}

@Composable
fun RewardStoreItemRow(
    reward: RewardItem,
    userPoints: Int,
    onInteract: () -> Unit
) {
    val canAfford = userPoints >= reward.costPoints

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = reward.isUnlocked || canAfford) { onInteract() },
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            width = 1.dp,
            color = if (reward.isUnlocked) GlowTeal.copy(alpha = 0.3f) else Color(0xFFE1E3E3)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Style icon badge
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (reward.isUnlocked) GlowTeal.copy(alpha = 0.12f) else Color(0xFFEFF1F1)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (reward.iconName) {
                            "ic_rain" -> Icons.Default.Cloud
                            "ic_fire" -> Icons.Default.LocalFireDepartment
                            "ic_music" -> Icons.Default.MusicNote
                            "ic_star" -> Icons.Default.Star
                            "ic_shield" -> Icons.Default.Shield
                            else -> Icons.Default.WorkspacePremium
                        },
                        contentDescription = null,
                        tint = if (reward.isUnlocked) GlowTeal else SoftGray
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        reward.title,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = DarkSlate
                    )
                    Text(
                        reward.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = SoftGray,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Action Button / cost display
            if (reward.isUnlocked) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GlowTeal.copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        if (reward.type == "SOUND_SCAPE") "Listen" else "Owned",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GlowTeal
                    )
                }
            } else {
                Button(
                    onClick = onInteract,
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlowAmber,
                        disabledContainerColor = Color(0xFFEFF1F1)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        "${reward.costPoints} pts",
                        color = if (canAfford) Color.Black else SoftGray,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}


// ==========================================
// --- SECTION 5: WEEKLY PROGRESS REPORT ---
// ==========================================

@Composable
fun FocusReportsScreen(
    stats: UserStats,
    sessions: List<FocusSessionLog>,
    apps: List<BlockedApp>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Report banner
        Text(
            "WEEK-O-METER INTELLIGENCE",
            style = MaterialTheme.typography.labelSmall,
            color = GlowTeal,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )

        // Custom canvas rendered Daily Activity Log Chart
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                     "SCREEN TIME VS FOCUS HOURS",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftGray,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Custom canvas chart diagram
                WeeklyChartsWidget()

                Spacer(modifier = Modifier.height(16.dp))

                // Chart indicator legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(GlowCrimson))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Screen Time (hrs)", style = MaterialTheme.typography.bodySmall, color = SoftGray)
                    Spacer(modifier = Modifier.width(20.dp))
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(GlowTeal))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Focused Hours", style = MaterialTheme.typography.bodySmall, color = SoftGray)
                }
            }
        }

        // Core Summary Metrics
        Text(
            "WEEKLY SUMMARY STATISTICS",
            style = MaterialTheme.typography.labelSmall,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryItemBlock(
                title = "Total Focused",
                value = "${stats.totalFocusMins}m",
                subText = "+45m vs last wk",
                icon = Icons.Default.Verified,
                color = GlowTeal,
                modifier = Modifier.weight(1f)
            )

            SummaryItemBlock(
                title = "Blocked Events",
                value = "142 sessions",
                subText = "Social detox peak",
                icon = Icons.Default.DoNotDisturbOn,
                color = GlowCrimson,
                modifier = Modifier.weight(1f)
            )
        }

        // Personalized Coach Guard advice recommendation panel
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFB2DFDB))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Icon(
                    Icons.Default.Psychology,
                    contentDescription = null,
                    tint = GlowAmber,
                    modifier = Modifier.size(36.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        "Guard Coach Advice",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF004D40)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        "Your Sunday was highly chaotic. However, your streak remains intact. " +
                                "By engaging a 25-minute Pomodoro at 09:00, you save an average of " +
                                "1.5 hours of unneeded Instagram doom-scrolling. Keep the Shield active!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF00695C)
                    )
                }
            }
        }

        // Sessions List History
        Text(
            "FOCUS SESSION SPRINT LOGS",
            style = MaterialTheme.typography.labelSmall,
            color = SoftGray,
            letterSpacing = 1.sp,
            modifier = Modifier.fillMaxWidth()
        )

        if (sessions.isEmpty()) {
            EmptyStateWidget(
                title = "Sprint Archive Silent",
                description = "No session logs registered for this period. Initiate your next Pomodoro focus block to catalog your analytics.",
                icon = Icons.Default.HourglassEmpty,
                iconColor = GlowTeal
            )
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sessions.forEach { log ->
                    SessionLogCard(log = log)
                }
            }
        }
    }
}

@Composable
fun WeeklyChartsWidget() {
    // 7 columns matching Mon - Sun values
    // Simulated values of screen time (crimson) vs focus hours (teal)
    // Values: Mon(4h screen, 2.5h focus), Tue(3h screen, 3h focus), Wed(2.5h screen, 4.5h focus), 
    // Thu(5h screen, 1.5h focus), Fri(2h screen, 5.5h focus), Sat(6h screen, 1h focus), Sun(5.5h screen, 2h focus)
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val screenTimeVals = listOf(4.2f, 3.0f, 2.3f, 4.8f, 1.8f, 5.8f, 5.2f)
    val focusHoursVals = listOf(2.5f, 3.2f, 4.8f, 1.5f, 5.5f, 0.8f, 2.1f)

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        val spacing = size.width / days.size
        val maxVal = 7f // Maximum hours scaled on y
        val canvasHeight = size.height - 30.dp.toPx()

        // Draw light dotted grid background
        for (i in 1..3) {
            val yPos = canvasHeight * (1f - (i / 3f))
            drawLine(
                color = Color(0xFF2C324E).copy(alpha = 0.5f),
                start = Offset(0f, yPos),
                end = Offset(size.width, yPos),
                strokeWidth = 1.dp.toPx()
            )
        }

        days.forEachIndexed { index, name ->
            val screenHeight = (screenTimeVals[index] / maxVal) * canvasHeight
            val focusHeight = (focusHoursVals[index] / maxVal) * canvasHeight

            val xGroupCenter = index * spacing + (spacing / 2)
            val barWidth = 10.dp.toPx()

            // Draw Screen Time Bar (Red)
            drawRect(
                color = GlowCrimson,
                topLeft = Offset(xGroupCenter - barWidth - 2.dp.toPx(), canvasHeight - screenHeight),
                size = Size(barWidth, screenHeight)
            )

            // Draw Focus Hours Bar (Teal)
            drawRect(
                color = GlowTeal,
                topLeft = Offset(xGroupCenter + 2.dp.toPx(), canvasHeight - focusHeight),
                size = Size(barWidth, focusHeight)
            )

            // Draw x text labels label
            // Since we can't easily draw system fonts with text easily inside raw canvas without native Paint,
            // we will simulate the labels with simple shapes or use native canvas paint.
        }
    }

    // Compose overlay for Weekday label texts to be perfectly clean and accessible
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        days.forEach { dayText ->
            Text(
                dayText,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = SoftGray,
                textAlign = Alignment.CenterHorizontally.toString().let { TextAlign.Center }
            )
        }
    }
}

@Composable
fun SummaryItemBlock(
    title: String,
    value: String,
    subText: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Icon(icon, contentDescription = null, tint = color)
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.labelSmall, color = SoftGray)
            Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = DarkSlate)
            Spacer(modifier = Modifier.height(2.dp))
            Text(subText, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
fun SessionLogCard(log: FocusSessionLog) {
    val formatter = remember { SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault()) }
    val timeLabelStatus = formatter.format(Date(log.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFE1E3E3))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GlowTeal.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AlarmOn, contentDescription = null, tint = GlowTeal, modifier = Modifier.size(18.dp))
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        log.label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = DarkSlate
                    )
                    Text(
                        timeLabelStatus,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedGray
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "+${log.pointsEarned} pts",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = GlowAmber
                )
                Text(
                    "${log.durationMinutes} mins sprint",
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftGray
                )
            }
        }
    }
}

@Composable
fun FocusOnboardingScreen(
    stats: UserStats,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    var currentStep by remember { mutableStateOf(0) }
    
    GlassmorphicScreen(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Progress dots indicator
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 16.dp)
            ) {
                repeat(4) { i ->
                    Box(
                        modifier = Modifier
                            .size(width = if (i == currentStep) 24.dp else 8.dp, height = 8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (i == currentStep) GlowTeal else Color(0x3E006A6A))
                            .animateContentSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Smooth spring page-swipe animated content deck
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInHorizontally { width -> width / 2 } + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                            .togetherWith(slideOutHorizontally { width -> -width / 2 } + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                    } else {
                        (slideInHorizontally { width -> -width / 2 } + fadeIn(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                            .togetherWith(slideOutHorizontally { width -> width / 2 } + fadeOut(animationSpec = spring(stiffness = Spring.StiffnessMediumLow)))
                    }
                },
                label = "OnboardingPageTransition",
                modifier = Modifier.weight(1f)
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (step) {
                        0 -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                // High Tech Kinetic Graphic with Pulsating Gradient Orbs
                                Box(
                                    modifier = Modifier
                                        .size(160.dp)
                                        .drawBehind {
                                            drawCircle(
                                                Brush.radialGradient(
                                                    colors = listOf(GlowTeal.copy(alpha = 0.25f), Color.Transparent),
                                                    center = center,
                                                    radius = size.minDimension / 1.4f
                                                )
                                            )
                                            drawCircle(
                                                color = GlowTeal,
                                                radius = size.minDimension / 3.2f,
                                                style = Stroke(width = 4.dp.toPx())
                                            )
                                            drawCircle(
                                                color = GlowGreen,
                                                radius = size.minDimension / 6.5f,
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Security,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }

                                Text(
                                    "FocusGuard",
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Black),
                                    color = DarkSlate,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    "Your ultimate cognitive sanctuary. Reclaim your biological time budget from manipulative algorithms using premium shield interceptors, focused Pomodoro sprints, and game-ified milestone rewards.",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = SoftGray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                        1 -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .background(GlowAmber.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.HourglassEmpty,
                                        contentDescription = null,
                                        tint = GlowAmber,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }

                                Text(
                                    "Select Social Budget",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                    color = DarkSlate,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    "How much screen time do you want to allocate for social channels per day? We find 120 minutes is ideal to preserve your subconscious focus.",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = SoftGray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                var sliderValue by remember { mutableStateOf(stats.dailyScreenTimeLimitMins.toFloat()) }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            "${sliderValue.toInt()} min Daily Limit",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = GlowTeal
                                        )
                                        Slider(
                                            value = sliderValue,
                                            onValueChange = {
                                                sliderValue = it
                                                viewModel.updateScreenTimeLimit(it.toInt())
                                            },
                                            valueRange = 30f..360f,
                                            steps = 11,
                                            colors = SliderDefaults.colors(
                                                thumbColor = GlowTeal,
                                                activeTrackColor = GlowTeal,
                                                inactiveTrackColor = Color(0x1F006A6A)
                                            )
                                        )
                                        Text(
                                            "Locks social categories automatically once exceeded.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedGray
                                        )
                                    }
                                }
                            }
                        }
                        2 -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .background(GlowGreen.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = GlowGreen,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }

                                Text(
                                    "Opal Shield Engine",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                    color = DarkSlate,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    "Engage the Shield Guard to enforce impenetrable environmental limits. It locks listed channels automatically during deep focus sprints.",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = SoftGray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = GlassCardBg),
                                    shape = RoundedCornerShape(24.dp),
                                    border = BorderStroke(1.dp, GlassBorderColor)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "Active Social Blackouts",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = DarkSlate
                                            )
                                            Text(
                                                "Restricts Instagram, TikTok, YouTube",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedGray
                                            )
                                        }
                                        var toggleState by remember { mutableStateOf(stats.isShieldActive) }
                                        Switch(
                                            checked = toggleState,
                                            onCheckedChange = {
                                                toggleState = it
                                                viewModel.toggleFocusShield()
                                            },
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = GlowGreen,
                                                checkedTrackColor = GlowGreen.copy(alpha = 0.3f)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                        3 -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(120.dp)
                                        .clip(CircleShape)
                                        .background(GlowAmber.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.EmojiEvents,
                                        contentDescription = null,
                                        tint = GlowAmber,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }

                                Text(
                                    "Unlock Focus Perks",
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                                    color = DarkSlate,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    "Save your streaks to accumulate Focus points. Exchange focus points in the marketplace to buy custom focus achievements and premium rain rainmaker sounds.",
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = SoftGray,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE0F2F1)),
                                    shape = RoundedCornerShape(20.dp),
                                    border = BorderStroke(1.dp, Color(0xFFB2DFDB))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.Stars,
                                            contentDescription = null,
                                            tint = GlowGreen,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            "Initial Balance: ${stats.points} Focus Points!",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF004D40)
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Controls Row (Back / Next / Finish) with bounce feedbacks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (currentStep > 0) {
                    TextButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.bounceClick { currentStep-- }
                    ) {
                        Text("Back", color = SoftGray, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Spacer(modifier = Modifier.width(48.dp))
                }

                Button(
                    onClick = {
                        if (currentStep < 3) {
                            currentStep++
                        } else {
                            viewModel.setCompletedOnboarding(true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GlowTeal),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .bounceClick {
                            if (currentStep < 3) {
                                currentStep++
                            } else {
                                viewModel.setCompletedOnboarding(true)
                            }
                        }
                ) {
                    Text(
                        text = if (currentStep < 3) "Next" else "Unlock FocusGuard",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FocusSettingsScreen(
    stats: UserStats,
    viewModel: FocusViewModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Settings Section Header
        Text(
            "PREMIUM COMPANION PROPERTIES",
            style = MaterialTheme.typography.labelSmall,
            color = GlowTeal,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        // Card 1: Configuration budget
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.HourglassEmpty, contentDescription = null, tint = GlowAmber)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Daily Limit Settings",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DarkSlate
                    )
                }

                Text(
                    "Define your target social channel limits. FocusGuard will warn when individual application usage exceeds this period.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )

                var currentMinsValue by remember(stats.dailyScreenTimeLimitMins) {
                    mutableStateOf(stats.dailyScreenTimeLimitMins.toFloat())
                }

                Slider(
                    value = currentMinsValue,
                    onValueChange = {
                        currentMinsValue = it
                        viewModel.updateScreenTimeLimit(it.toInt())
                    },
                    valueRange = 30f..360f,
                    steps = 11,
                    colors = SliderDefaults.colors(
                        thumbColor = GlowTeal,
                        activeTrackColor = GlowTeal,
                        inactiveTrackColor = Color(0xFFEFF1F1)
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Min: 30m", style = MaterialTheme.typography.labelSmall, color = SoftGray)
                    Text(
                        "Current: ${currentMinsValue.toInt()} mins",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = GlowTeal
                    )
                    Text("Max: 6 hrs", style = MaterialTheme.typography.labelSmall, color = SoftGray)
                }
            }
        }

        // Card 2: App Notification and Alerts Engine
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = GlowGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Focus Cooldown Alerts",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkSlate
                        )
                    }

                    Switch(
                        checked = stats.alertsEnabled,
                        onCheckedChange = { viewModel.toggleAlerts() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = GlowGreen,
                            checkedTrackColor = GlowGreen.copy(alpha = 0.3f),
                            uncheckedThumbColor = MutedGray,
                            uncheckedTrackColor = Color(0xFFEFF1F1)
                        )
                    )
                }

                Text(
                    "Receive high-frequency buzz prompts when you begin scrolling on blocked vectors during your shield window.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )
            }
        }

        // Card 3: Guide Walkthrough and Onboarding Replay
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardBg),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFE1E3E3))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Help, contentDescription = null, tint = GlowTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Walkthrough Guide",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = DarkSlate
                    )
                }

                Text(
                    "Want to re-read the startup tutorial? Replay the premium onboarding process to check the operational strategies of FocusGuard.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedGray
                )

                OutlinedButton(
                    onClick = { viewModel.setCompletedOnboarding(false) },
                    border = BorderStroke(1.dp, GlowTeal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null, tint = GlowTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Replay Onboarding Tour", color = GlowTeal, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Card 4: Technical Diagnostics & Factory Reset
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE7E9)),
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFFF9D0D4))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Dangerous, contentDescription = null, tint = GlowCrimson)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Developer Sandboxing Labs",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color(0xFF3F0006)
                    )
                }

                Text(
                    "Perform a complete restore. This will safely reset focus session metrics, clear points to standard starting limits (1500 XP), and return settings templates.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF3F0006)
                )

                Button(
                    onClick = { viewModel.factoryResetData() },
                    colors = ButtonDefaults.buttonColors(containerColor = GlowCrimson),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Factory Reset Databases", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Meta Footer
        Text(
            "FocusGuard MVP Alpha build v1.4.2\nUsing local SQLite Room databases",
            style = MaterialTheme.typography.labelSmall,
            color = MutedGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
