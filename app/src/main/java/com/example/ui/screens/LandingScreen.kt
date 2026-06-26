package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.Appointment
import com.example.data.KnowledgeResource
import com.example.data.Professional
import com.example.data.UserProfile
import com.example.ui.MainViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.Dp
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.spring
import androidx.compose.material.icons.automirrored.filled.ArrowBack

data class LogoPreset(
    val id: Int,
    val name: String,
    val symbol: String,
    val description: String,
    val accentColor: Color,
    val bannerText: String
)

val AppLogoPresets = listOf(
    LogoPreset(0, "Lavender Lotus", "🌸", "Mindful lotus matching default theme.", Color(0xFF818CF8), "Lotus Sanctuary"),
    LogoPreset(1, "Celestial Moon", "🌙", "Radiant golden crescent glowing in the night.", Color(0xFFFCD34D), "Midnight Rest"),
    LogoPreset(2, "Serene Pine", "🌲", "Fresh emerald forest bringing peaceful calm.", Color(0xFF10B981), "Pine Forest"),
    LogoPreset(3, "Harmony Wave", "🌊", "Flowing ocean cyan bringing clarity and balance.", Color(0xFF38BDF8), "Ocean Calm"),
    LogoPreset(4, "Golden Sunrise", "🌅", "Warm sunrise glow of hope and healing.", Color(0xFFFB923C), "Morning Glow"),
    LogoPreset(5, "Peaceful Dove", "🕊️", "Gentle pure white dove of inner tranquility.", Color(0xFFC084FC), "Peace & Grace")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LandingScreen(
    viewModel: MainViewModel,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val profile by viewModel.userProfile.collectAsState()
    val activeLogoIndex = profile?.logoIndex ?: 0
    val activeLogoPreset = AppLogoPresets.getOrElse(activeLogoIndex) { AppLogoPresets[0] }
    val activeAccentColor = activeLogoPreset.accentColor

    // Dialog state controllers
    var showBookingDialog by remember { mutableStateOf<Professional?>(null) }
    var showReviewDialog by remember { mutableStateOf<Professional?>(null) }
    var showPolicyDialog by remember { mutableStateOf(false) }
    var showAvatarDialog by remember { mutableStateOf(false) }
    var showLogoDialog by remember { mutableStateOf(false) }

    // Navigation and tab controllers
    var currentTab by remember { mutableStateOf(0) }
    var activeToolkitSubScreen by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightIndigo)
    ) {
        // Main Landing Scaffold
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(activeAccentColor.copy(alpha = 0.3f), activeAccentColor.copy(alpha = 0.15f))
                                        )
                                    )
                                    .border(1.5.dp, activeAccentColor, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(activeLogoPreset.symbol, style = MaterialTheme.typography.titleMedium)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Heal Me",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = PureCreamText
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MidnightIndigo.copy(alpha = 0.95f)
                    ),
                    actions = {
                        var menuExpanded by remember { mutableStateOf(false) }
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.testTag("kebab_menu_button")
                        ) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Menu", tint = MoonlitLavender)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false },
                            modifier = Modifier.background(DeepPurpleGrey)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Trust & Privacy", color = PureCreamText) },
                                onClick = {
                                    menuExpanded = false
                                    showPolicyDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.Info, contentDescription = null, tint = MoonlitLavender) }
                            )
                            DropdownMenuItem(
                                text = { Text("Customize App Logo", color = PureCreamText) },
                                onClick = {
                                    menuExpanded = false
                                    showLogoDialog = true
                                },
                                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null, tint = MoonlitLavender) }
                            )
                            DropdownMenuItem(
                                text = { Text("Sign Out", color = AlertCrimson) },
                                onClick = {
                                    menuExpanded = false
                                    viewModel.signOut()
                                    onSignOut()
                                },
                                leadingIcon = { Icon(Icons.Default.ExitToApp, contentDescription = null, tint = AlertCrimson) }
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MidnightIndigo.copy(alpha = 0.95f),
                    tonalElevation = 8.dp
                ) {
                    listOf(
                        Triple(0, "Home", Icons.Default.Home),
                        Triple(1, "Luna AI", Icons.Default.Face),
                        Triple(2, "Sounds", Icons.Default.PlayArrow),
                        Triple(3, "Toolkit", Icons.Default.CheckCircle)
                    ).forEach { (index, label, icon) ->
                        val isSelected = currentTab == index
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                currentTab = index
                                if (index != 3) {
                                    activeToolkitSubScreen = null
                                }
                            },
                            icon = { Icon(icon, contentDescription = label, tint = if (isSelected) MidnightIndigo else MoonlitLavender) },
                            label = { Text(label, color = if (isSelected) WarmHealingGlow else StarLightText, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = MoonlitLavender,
                                selectedIconColor = MidnightIndigo,
                                unselectedIconColor = MoonlitLavender
                            )
                        )
                    }
                }
            },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AnimatedContent(
                    targetState = currentTab,
                    label = "TabTransition",
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        fadeIn(animationSpec = tween(200)) togetherWith fadeOut(animationSpec = tween(200))
                    }
                ) { tab ->
                    when (tab) {
                        0 -> HomeScreen(
                            profile = profile,
                            viewModel = viewModel,
                            onNavigateToTab = { targetTab ->
                                currentTab = targetTab
                                activeToolkitSubScreen = null
                            },
                            onNavigateToSubScreen = { subScreen ->
                                currentTab = 3
                                activeToolkitSubScreen = subScreen
                            },
                            onChangeAvatarClick = { showAvatarDialog = true },
                            onChangeLogoClick = { showLogoDialog = true }
                        )
                        1 -> LunaChatSection(viewModel)
                        2 -> SoothingMusicTabScreen(viewModel)
                        3 -> ToolkitTabScreen(
                            viewModel = viewModel,
                            activeSubScreen = activeToolkitSubScreen,
                            onNavigateToSubScreen = { activeToolkitSubScreen = it },
                            onBookSession = { showBookingDialog = it },
                            onWriteReview = { showReviewDialog = it },
                            context = context,
                            profile = profile
                        )
                    }
                }
            }
        }

        // Professional Booking Dialog
        showBookingDialog?.let { prof ->
            BookingDialog(
                professional = prof,
                onDismiss = { showBookingDialog = null },
                onConfirm = { date, time, notes ->
                    viewModel.bookProfessionalSession(prof.id, prof.name, date, time, notes)
                    showBookingDialog = null
                }
            )
        }

        // Review Submission Dialog
        showReviewDialog?.let { prof ->
            ReviewDialog(
                professional = prof,
                onDismiss = { showReviewDialog = null },
                onConfirm = { rating, comment ->
                    viewModel.submitReview(prof.id, profile?.name ?: "Anonymous", rating, comment)
                    showReviewDialog = null
                }
            )
        }

        // Trust & Privacy Dialog
        if (showPolicyDialog) {
            TrustPrivacyDialog(onDismiss = { showPolicyDialog = false })
        }

        // Choose App Profile Picture Dialog
        if (showAvatarDialog) {
            AvatarSelectionDialog(
                currentAvatarIndex = profile?.avatarIndex ?: 0,
                onDismiss = { showAvatarDialog = false },
                onAvatarSelected = { index ->
                    viewModel.updateAvatar(index)
                    showAvatarDialog = false
                }
            )
        }

        // Choose App Logo & Accent Theme Dialog
        if (showLogoDialog) {
            LogoSelectionDialog(
                currentLogoIndex = profile?.logoIndex ?: 0,
                onDismiss = { showLogoDialog = false },
                onLogoSelected = { index ->
                    viewModel.updateAppLogo(index)
                    showLogoDialog = false
                }
            )
        }
    }
}

// Avatar selection structures
data class AvatarPreset(val emoji: String, val name: String, val startColor: Color, val endColor: Color)

val avatarPresets = listOf(
    AvatarPreset("🌸", "Zen Lotus", Color(0xFF4F46E5), Color(0xFF06B6D4)), // Purple-cyan
    AvatarPreset("🌙", "Cozy Moon", Color(0xFF1E1B4B), Color(0xFFD97706)),  // Indigo-amber
    AvatarPreset("🌲", "Serene Pine", Color(0xFF064E3B), Color(0xFF10B981)), // Green-emerald
    AvatarPreset("🌅", "Golden Sun", Color(0xFF7C2D12), Color(0xFFF59E0B)),  // Rust-yellow
    AvatarPreset("🌊", "Calm Waves", Color(0xFF0F172A), Color(0xFF0284C7)),  // Slate-sky
    AvatarPreset("⭐", "Astral Sky", Color(0xFF1E293B), Color(0xFF818CF8))   // Cosmic indigo
)

@Composable
fun ProfileAvatar(
    avatarIndex: Int,
    size: Dp = 64.dp,
    onClick: () -> Unit = {}
) {
    val preset = avatarPresets.getOrElse(avatarIndex) { avatarPresets[0] }
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(preset.startColor, preset.endColor)))
            .border(2.dp, PureCreamText.copy(alpha = 0.8f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = preset.emoji,
            style = MaterialTheme.typography.titleLarge.copy(fontSize = (size.value * 0.45).sp),
            textAlign = TextAlign.Center
        )
    }
}

data class QuickTriggerItem(val emoji: String, val title: String, val desc: String, val onClick: () -> Unit)

@Composable
fun HomeScreen(
    profile: UserProfile?,
    viewModel: MainViewModel,
    onNavigateToTab: (Int) -> Unit,
    onNavigateToSubScreen: (String) -> Unit,
    onChangeAvatarClick: () -> Unit,
    onChangeLogoClick: () -> Unit
) {
    val activeLogoIndex = profile?.logoIndex ?: 0
    val activeLogoPreset = AppLogoPresets.getOrElse(activeLogoIndex) { AppLogoPresets[0] }
    val activeAccentColor = activeLogoPreset.accentColor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Welcoming Card (BIG & BOLD BOX)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(3.dp, activeAccentColor)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(
                    text = "Welcome to your quiet space,",
                    style = MaterialTheme.typography.titleMedium,
                    color = StarLightText,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = if (profile != null && profile.name.isNotEmpty()) profile.name else "Friend",
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                    color = activeAccentColor,
                    fontWeight = FontWeight.Black
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Small role description
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(activeAccentColor.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Role: ${profile?.role ?: "Guest"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = activeAccentColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = "Heal Me is a quiet, judgment-free space to ease your mind, find support, and rest. Take your time, there is absolutely no rush.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = PureCreamText,
                    lineHeight = 24.sp
                )
            }
        }
        
        // Beautiful "Soothing Sounds" Hero banner (BIG & BOLD BOX)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 28.dp)
                .clickable { onNavigateToTab(2) },
            colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(3.dp, activeAccentColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                Image(
                    painter = painterResource(id = AppResources.heroBanner),
                    contentDescription = "Healing Calm Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MidnightIndigo.copy(alpha = 0.9f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp)
                ) {
                    Text(
                        text = "🎧 Soothing Sounds Sanctuary",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Black,
                        color = PureCreamText
                    )
                    Text(
                        text = "Listen to gentle, healing frequencies",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarLightText,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // Module Quick Triggers Header
        Text(
            text = "Explore Calming Sanctuary",
            style = MaterialTheme.typography.titleLarge,
            color = PureCreamText,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 16.dp)
        )

        val quickTriggers = listOf(
            QuickTriggerItem("💬", "Luna AI Companion", "Chat anytime with our kind, friendly AI.", { onNavigateToTab(1) }),
            QuickTriggerItem("🫁", "Quiet Box Breathing", "Calm your breathing with our 4-second timer.", { onNavigateToSubScreen("breathing") }),
            QuickTriggerItem("🧊", "Cold Water Reset", "A quick splash of water to slow your heart rate.", { onNavigateToSubScreen("water") }),
            QuickTriggerItem("📝", "Daily Self-Care Check-in", "Check in on your daily mood and habits.", { onNavigateToSubScreen("routine") }),
            QuickTriggerItem("🤝", "Licensed Counselors", "Find and book direct support sessions.", { onNavigateToSubScreen("professionals") }),
            QuickTriggerItem("🧠", "Peaceful Readings", "Read simple summaries on dealing with stress.", { onNavigateToSubScreen("knowledge") }),
            QuickTriggerItem("🚨", "Emergency Helplines", "Immediate contact list for urgent help.", { onNavigateToSubScreen("crisis") })
        )

        // Module Quick Triggers (BIG & BOLD BOXES SIDE-BY-SIDE)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val rows = quickTriggers.chunked(2)
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { trigger ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(160.dp)
                                .clickable { trigger.onClick() },
                            colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(2.dp, activeAccentColor.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                                horizontalAlignment = Alignment.Start
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(activeAccentColor.copy(alpha = 0.15f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(trigger.emoji, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowRight,
                                        contentDescription = "Open",
                                        tint = activeAccentColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                
                                Column {
                                    Text(
                                        text = trigger.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Black,
                                            lineHeight = 18.sp
                                        ),
                                        color = PureCreamText,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = trigger.desc,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp
                                        ),
                                        color = StarLightText,
                                        maxLines = 2,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                    if (rowItems.size < 2) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun AvatarSelectionDialog(
    currentAvatarIndex: Int,
    onDismiss: () -> Unit,
    onAvatarSelected: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, SoftDuskViolet),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Change App Picture",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureCreamText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Choose a peaceful picture for your profile card.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarLightText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // 3x2 Grid for avatars
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val chunks = avatarPresets.chunked(3)
                    chunks.forEachIndexed { rowIndex, chunk ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            chunk.forEachIndexed { colIndex, preset ->
                                val index = rowIndex * 3 + colIndex
                                val isSelected = currentAvatarIndex == index
                                
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) MoonlitLavender.copy(alpha = 0.15f) else Color.Transparent)
                                        .clickable { onAvatarSelected(index) }
                                        .padding(8.dp)
                                ) {
                                    ProfileAvatar(
                                        avatarIndex = index,
                                        size = 56.dp,
                                        onClick = { onAvatarSelected(index) }
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preset.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) WarmHealingGlow else StarLightText,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                
                TextButton(
                    onClick = onDismiss,
                    colors = ButtonDefaults.textButtonColors(contentColor = MoonlitLavender)
                ) {
                    Text("Close", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class Soundscape(
    val emoji: String,
    val title: String,
    val desc: String,
    val freq: Double,
    val color: Color
)

val soundscapes = listOf(
    Soundscape("🌧️", "Rain on Autumn Leaves", "Soft raindrops with stress-releasing frequency (432 Hz). Ideal for a quiet focus.", 432.0, Color(0xFF6366F1)),
    Soundscape("🌌", "Celestial Deep Peace", "Comforting healing tone (528 Hz). Great for finding total inner calm and rest.", 528.0, Color(0xFFEC4899)),
    Soundscape("🌊", "Calming Sea Waves", "The gentle rhythm of ocean tide waves (396 Hz). Helps let go of fear and worries.", 396.0, Color(0xFF06B6D4)),
    Soundscape("🌲", "Deep Forest Streams", "Quiet forest creek with soothing connection (639 Hz). Perfect for drifting off to sleep.", 639.0, Color(0xFF10B981)),
    Soundscape("🧘", "Grounding Resonance", "Deep relaxing frequency (174 Hz) to dissolve physical tension and soothe pain.", 174.0, Color(0xFF8B5CF6)),
    Soundscape("🌸", "Aura Awakening Chimes", "Intuition-enhancing frequency (852 Hz) to reconnect with self-awareness and pure love.", 852.0, Color(0xFFF59E0B)),
    Soundscape("🍃", "Whispering Mountain Winds", "Regenerative breeze soundscapes (741 Hz) to cleanse environmental stress and focus minds.", 741.0, Color(0xFFEAB308)),
    Soundscape("✨", "Cosmic Crown Chords", "A high-dimensional frequency (963 Hz) designed to elevate consciousness and find universal light.", 963.0, Color(0xFFA855F7))
)

@Composable
fun SoothingMusicTabScreen(viewModel: MainViewModel) {
    val isPlaying by viewModel.isMusicPlaying.collectAsState()
    val selectedFreq by viewModel.selectedFreq.collectAsState()
    
    val activeSoundscape = soundscapes.firstOrNull { it.freq == selectedFreq } ?: soundscapes[0]
    
    // Track simulated progress state
    var progress by remember { mutableStateOf(0.12f) }
    
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                kotlinx.coroutines.delay(1000L)
                progress += 0.005f
                if (progress >= 1.0f) {
                    progress = 0.0f
                }
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Soothing Sounds Section",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = PureCreamText
        )
        Text(
            text = "Play therapeutic soundscapes to clear your mind and rest.",
            style = MaterialTheme.typography.bodyMedium,
            color = StarLightText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )
        
        // Active Player Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SoftDuskViolet)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulse Visualizer Disk
                val diskScale by animateFloatAsState(
                    targetValue = if (isPlaying) 1.1f else 1.0f,
                    animationSpec = spring(),
                    label = "disk_pulse"
                )
                
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .scale(diskScale)
                        .background(
                            Brush.sweepGradient(
                                listOf(activeSoundscape.color, MidnightIndigo, activeSoundscape.color)
                            )
                        )
                        .border(4.dp, PureCreamText.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .background(MidnightIndigo)
                    ) {
                        Text(
                            text = activeSoundscape.emoji,
                            style = MaterialTheme.typography.displayMedium,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(20.dp))
                
                Text(
                    text = activeSoundscape.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = PureCreamText
                )
                Text(
                    text = "Therapeutic Frequency: ${activeSoundscape.freq.toInt()} Hz",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmHealingGlow,
                    fontWeight = FontWeight.SemiBold
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = activeSoundscape.desc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarLightText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                
                Spacer(modifier = Modifier.height(20.dp))
                
                // Track Progress Bar
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                        color = MoonlitLavender,
                        trackColor = DeepSpaceBlue
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val totalSeconds = 600
                        val currentSeconds = (progress * totalSeconds).toInt()
                        Text(
                            text = String.format("%02d:%02d", currentSeconds / 60, currentSeconds % 60),
                            style = MaterialTheme.typography.labelSmall,
                            color = StarLightText
                        )
                        Text(
                            text = "10:00",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarLightText
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Main Play Control Button
                IconButton(
                    onClick = { viewModel.toggleMusic() },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(if (isPlaying) AlertCrimson else MoonlitLavender)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause Soundscape",
                        tint = MidnightIndigo,
                        modifier = Modifier.size(32.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = if (isPlaying) "Sound is active. Close eyes & breathe slowly." else "Sound is resting.",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPlaying) SoftGreen else StarLightText
                )
            }
        }
        
        // Soundscape List Choice
        Text(
            text = "Choose a Soundscape",
            style = MaterialTheme.typography.titleMedium,
            color = PureCreamText,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp)
        )
        
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            soundscapes.forEach { track ->
                val isSelected = selectedFreq == track.freq
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.setMusicFrequency(track.freq)
                            if (!isPlaying) {
                                viewModel.toggleMusic()
                            }
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) DeepSpaceBlue else DeepPurpleGrey
                    ),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, if (isSelected) MoonlitLavender else SoftDuskViolet)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(track.color.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(track.emoji, style = MaterialTheme.typography.titleMedium)
                        }
                        
                        Spacer(modifier = Modifier.width(16.dp))
                        
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) WarmHealingGlow else PureCreamText
                            )
                            Text(
                                text = "${track.freq.toInt()} Hz therapeutic tone",
                                style = MaterialTheme.typography.bodySmall,
                                color = StarLightText
                            )
                        }
                        
                        if (isSelected && isPlaying) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Active",
                                tint = MoonlitLavender
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = StarLightText
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(28.dp))
        
        // Detailed Science Explanation Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, SoftDuskViolet)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Text(
                        text = "🧠",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "The Science of Sound Therapy",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = WarmHealingGlow
                    )
                }
                
                Text(
                    text = "Sound therapy and Solfeggio frequencies interact directly with our brainwaves and nervous system to promote emotional healing and balance:",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureCreamText,
                    modifier = Modifier.padding(bottom = 16.dp),
                    lineHeight = 16.sp
                )
                
                val benefits = listOf(
                    Triple("🔄", "Calming the Amygdala", "Gentle continuous sounds like rainfall or ocean waves deactivate the brain's survival threat system (the amygdala), immediately reducing cortisol and adrenaline production."),
                    Triple("⚡", "Solfeggio Resonance", "Solfeggio frequencies (like 174 Hz, 396 Hz, 432 Hz, and 528 Hz) are ancient sonic vibrations that sync with the body’s natural electromagnetic bio-rhythms, helping to re-harmonize cellular structures."),
                    Triple("💤", "Sleep & Delta Waves", "Rhythmic patterns like forest streams encourage the brain to transition from active Beta waves into deeply relaxed Alpha, Theta, and eventually restorative Delta sleep wave states."),
                    Triple("🎯", "Mindful Attention", "Using soundscapes as a focal point ('sound-based meditation') creates a gentle anchor that prevents thoughts from drifting, improving stress resilience and mental clarity.")
                )
                
                benefits.forEachIndexed { index, benefit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(activeSoundscape.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(benefit.first, style = MaterialTheme.typography.bodyMedium)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = benefit.second,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PureCreamText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = benefit.third,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarLightText,
                                lineHeight = 14.sp
                            )
                        }
                    }
                    if (index < benefits.size - 1) {
                        Spacer(
                            modifier = Modifier
                                .padding(vertical = 10.dp)
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(SoftDuskViolet.copy(alpha = 0.3f))
                        )
                    }
                }
            }
        }
    }
}

data class ToolkitItem(val emoji: String, val title: String, val description: String, val screenId: String)

@Composable
fun ToolkitTabScreen(
    viewModel: MainViewModel,
    activeSubScreen: String?,
    onNavigateToSubScreen: (String?) -> Unit,
    onBookSession: (Professional) -> Unit,
    onWriteReview: (Professional) -> Unit,
    context: android.content.Context,
    profile: UserProfile?
) {
    val activeLogoIndex = profile?.logoIndex ?: 0
    val activeLogoPreset = AppLogoPresets.getOrElse(activeLogoIndex) { AppLogoPresets[0] }
    val activeAccentColor = activeLogoPreset.accentColor

    if (activeSubScreen == null) {
        // Show Toolkit Grid Menu (Avoid scrolling navigation & use clean nested triggers instead)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Toolkit",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = PureCreamText
            )
            Text(
                text = "Interactive calming exercises and clinical support modules.",
                style = MaterialTheme.typography.bodyMedium,
                color = StarLightText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )
            
            val tools = listOf(
                ToolkitItem("🫁", "Quiet Box Breathing", "A relaxing 4-second breathing timer.", "breathing"),
                ToolkitItem("🖐️", "5-4-3-2-1 Grounding", "Relax your mind by noticing sights and sounds.", "grounding"),
                ToolkitItem("🧊", "Cold Water Reset", "Splash cold water to slow your heart rate down.", "water"),
                ToolkitItem("📝", "Daily Self-Care Habits", "Keep track of small habits and your daily mood.", "routine"),
                ToolkitItem("🤝", "Therapist Directory", "Find and book appointments with counselors.", "professionals"),
                ToolkitItem("🧠", "Peaceful Guidebooks", "Read simple, short advice on stress & anxiety.", "knowledge"),
                ToolkitItem("🎓", "Caring Companion Quiz", "Take a short quiz to learn how to help others.", "quiz"),
                ToolkitItem("🚨", "Crisis Support Helplines", "Find free, official contact lines for urgent help.", "crisis")
            )
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                val rows = tools.chunked(2)
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { tool ->
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(160.dp)
                                    .clickable { onNavigateToSubScreen(tool.screenId) },
                                colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                                shape = RoundedCornerShape(20.dp),
                                border = BorderStroke(2.dp, activeAccentColor.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.SpaceBetween,
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(activeAccentColor.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(tool.emoji, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowRight,
                                            contentDescription = "Drill Down",
                                            tint = activeAccentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    
                                    Column {
                                        Text(
                                            text = tool.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Black,
                                                lineHeight = 18.sp
                                            ),
                                            color = PureCreamText,
                                            maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = tool.description,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontSize = 11.sp,
                                                lineHeight = 14.sp
                                            ),
                                            color = StarLightText,
                                            maxLines = 2,
                                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                        if (rowItems.size < 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    } else {
        // Show Drill-down Sub-screen with a back button (Nested Navigation)
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onNavigateToSubScreen(null) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Default.ArrowBack,
                        contentDescription = "Back to Toolkit Menu",
                        tint = activeAccentColor
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when (activeSubScreen) {
                        "breathing" -> "Box Breathing Timer"
                        "grounding" -> "Grounding Exercise"
                        "water" -> "Cold Water Reset"
                        "routine" -> "Daily Habits Checklist"
                        "professionals" -> "Support Directory"
                        "knowledge" -> "Knowledge Guides"
                        "quiz" -> "Listener Companion Path"
                        "crisis" -> "Emergency Helplines"
                        else -> "Calming Exercise"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = PureCreamText
                )
            }
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                when (activeSubScreen) {
                    "breathing" -> BoxBreathingView(viewModel)
                    "grounding" -> GroundingExerciseView(viewModel)
                    "water" -> ColdWaterResetView(viewModel)
                    "routine" -> DailyRoutineSection(viewModel)
                    "professionals" -> ProfessionalSessionsSection(viewModel, onBookSession, onWriteReview)
                    "knowledge" -> KnowledgeHubSection(viewModel)
                    "quiz" -> StorygoerQuizSection(viewModel, profile?.role == "Storygoer", profile?.isApprovedListener == true)
                    "crisis" -> CrisisHelplinesSection(context)
                }
            }
        }
    }
}

// Helper to resolve section icons
fun getSectionIcon(index: Int): androidx.compose.ui.graphics.vector.ImageVector {
    return when (index) {
        0 -> Icons.Default.Home
        1 -> Icons.Default.Face
        2 -> Icons.Default.PlayArrow
        3 -> Icons.Default.Person
        4 -> Icons.Default.Info
        5 -> Icons.Default.CheckCircle
        6 -> Icons.Default.Check
        7 -> Icons.Default.Warning
        else -> Icons.Default.Info
    }
}

// Side Dot Indicator for section scroll indicators
@Composable
fun SideDotIndicator(
    sectionsCount: Int,
    activeSectionIndex: Int,
    sectionNames: List<String>,
    onDotClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(44.dp)
            .wrapContentHeight()
            .testTag("side_dot_indicator"),
        colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, SoftDuskViolet.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            for (i in 0 until sectionsCount) {
                val isActive = i == activeSectionIndex
                val size by animateFloatAsState(targetValue = if (isActive) 12f else 6f, label = "dot_size")
                val color = if (isActive) MoonlitLavender else SoftDuskViolet

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onDotClick(i) },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(size.dp)
                            .clip(CircleShape)
                            .background(color)
                    )
                }
            }
        }
    }
}

// --- Content Section Composables ---

@Composable
fun HeroAndOverviewSection(
    userName: String,
    userRole: String,
    coroutineScope: CoroutineScope,
    listState: LazyListState
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column {
            // Visual Moonlit Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = AppResources.heroBanner),
                    contentDescription = "Healing Night Background",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Overlay Gradient
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, MidnightIndigo.copy(alpha = 0.9f))
                            )
                        )
                )

                // Welcome overlay text
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Salam & Welcome,",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureCreamText
                    )
                    Text(
                        text = userName.ifEmpty { "Guest Searcher" },
                        style = MaterialTheme.typography.displayMedium,
                        color = WarmHealingGlow,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Role tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MoonlitLavender)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = userRole,
                        style = MaterialTheme.typography.labelSmall,
                        color = MidnightIndigo,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Welcome to your judgment-free mental support sanctuary. Here, we offer emotional backing, professional guidance, and tools to help you breathe.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarLightText
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Explore Sanctuary Modules",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureCreamText,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Overview Grid of modules (quick navigations)
                val gridItems = listOf(
                    Triple("Luna AI", Icons.Default.Face, 1),
                    Triple("Self-Help", Icons.Default.PlayArrow, 2),
                    Triple("Professionals", Icons.Default.Person, 3),
                    Triple("Knowledge", Icons.Default.Info, 4),
                    Triple("Mood Tracking", Icons.Default.CheckCircle, 5),
                    Triple("Listener Quiz", Icons.Default.Check, 6),
                    Triple("Crisis Lines", Icons.Default.Warning, 7)
                )

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems.forEach { item ->
                        Card(
                            modifier = Modifier
                                .width(100.dp)
                                .clickable {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(item.third)
                                    }
                                },
                            colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                            border = BorderStroke(1.dp, SoftDuskViolet.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(item.second, contentDescription = null, tint = MoonlitLavender, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureCreamText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LunaChatSection(viewModel: MainViewModel) {
    val history by viewModel.chatHistory.collectAsState()
    val isLoading by viewModel.isChatLoading.collectAsState()
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Scroll to bottom when new messages arrive
    LaunchedEffect(history.size) {
        if (history.isNotEmpty()) {
            listState.animateScrollToItem(history.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("luna_chat_section")
    ) {
        // Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SoftDuskViolet)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MoonlitLavender),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Face, contentDescription = "Luna", tint = MidnightIndigo)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = "Luna — AI Support Companion", style = MaterialTheme.typography.titleMedium, color = PureCreamText)
                    Text(text = "Empathetic listener & bridge", style = MaterialTheme.typography.labelSmall, color = SoftGreen)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { viewModel.clearChat() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear Chat", tint = StarLightText)
                }
            }
        }

        // Chat display box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(20.dp))
                .background(DeepSpaceBlue)
                .border(1.5.dp, SoftDuskViolet.copy(alpha = 0.5f))
                .padding(10.dp)
        ) {
            if (history.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Hello! I am Luna, your support bridge.\nFeel free to write anything. I will listen without judgment.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarLightText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history) { msg ->
                        val isUser = msg.first == "user"
                        val bg = if (isUser) MoonlitLavender else DeepPurpleGrey
                        val textCol = if (isUser) MidnightIndigo else PureCreamText
                        val align = if (isUser) Alignment.End else Alignment.Start

                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                            Card(
                                shape = RoundedCornerShape(
                                    topStart = 16.dp,
                                    topEnd = 16.dp,
                                    bottomStart = if (isUser) 16.dp else 4.dp,
                                    bottomEnd = if (isUser) 4.dp else 16.dp
                                ),
                                colors = CardDefaults.cardColors(containerColor = bg),
                                modifier = Modifier.widthIn(max = 240.dp)
                            ) {
                                Text(
                                    text = msg.second,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = textCol,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                            Text(
                                text = if (isUser) "You" else "Luna",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarLightText,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DeepSpaceBlue.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MoonlitLavender)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Message send box
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = { messageText = it },
                placeholder = { Text("How are you feeling today?", color = StarLightText) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MoonlitLavender,
                    unfocusedBorderColor = SoftDuskViolet,
                    focusedTextColor = PureCreamText,
                    unfocusedTextColor = PureCreamText
                ),
                maxLines = 2
            )
            IconButton(
                onClick = {
                    if (messageText.trim().isNotEmpty()) {
                        viewModel.sendMessageToLuna(messageText)
                        messageText = ""
                    }
                },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MoonlitLavender)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = MidnightIndigo)
            }
        }
    }
}

@Composable
fun SelfHelpToolkitSection(viewModel: MainViewModel) {
    var activeTool by remember { mutableStateOf("breathing") }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("self_help_section"),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Self-Help Toolkit",
                style = MaterialTheme.typography.titleMedium,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Interactive grounding methods & breathing controls",
                style = MaterialTheme.typography.labelSmall,
                color = StarLightText
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sub-navigation tabs
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Pair("breathing", "Box Breathing"),
                    Pair("grounding", "5-4-3-2-1 Grounding"),
                    Pair("water", "Cold Water Reset"),
                    Pair("music", "Soothing Synthesizer")
                ).forEach { tab ->
                    val isSelected = activeTool == tab.first
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MoonlitLavender else DeepSpaceBlue)
                            .clickable { activeTool = tab.first }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab.second,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MidnightIndigo else StarLightText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Active Tool view
            AnimatedContent(targetState = activeTool, label = "activeTool") { tool ->
                when (tool) {
                    "breathing" -> BoxBreathingView(viewModel)
                    "grounding" -> GroundingExerciseView(viewModel)
                    "water" -> ColdWaterResetView(viewModel)
                    "music" -> SoothingMusicView(viewModel)
                }
            }
        }
    }
}

@Composable
fun BoxBreathingView(viewModel: MainViewModel) {
    val isBreathingActive by viewModel.isBreathingActive.collectAsState()
    val breathingPhase by viewModel.breathingPhase.collectAsState()
    val breathingState by viewModel.breathingState.collectAsState()
    val breathingProgress by viewModel.breathingProgress.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "4-4-4-4 Technique",
            style = MaterialTheme.typography.labelLarge,
            color = WarmHealingGlow
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Visual breathing indicator sphere with animated breath scale
        val scale = when (breathingPhase) {
            "Inhale" -> 0.4f + (0.6f * breathingProgress)
            "Hold In" -> 1.0f
            "Exhale" -> 1.0f - (0.6f * breathingProgress)
            "Hold Out" -> 0.4f
            else -> 0.5f
        }

        Box(
            modifier = Modifier
                .size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            // Background pulsing rings
            Box(
                modifier = Modifier
                    .size((160 * scale).dp)
                    .clip(CircleShape)
                    .background(MoonlitLavender.copy(alpha = 0.2f))
                    .border(2.dp, MoonlitLavender, CircleShape)
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = breathingPhase,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureCreamText,
                    fontWeight = FontWeight.Bold
                )
                if (isBreathingActive) {
                    Text(
                        text = "${(4 - (breathingProgress * 4).toInt()).coerceIn(1, 4)}s remaining",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarLightText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = breathingState,
            style = MaterialTheme.typography.bodyMedium,
            color = PureCreamText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                if (isBreathingActive) viewModel.stopBoxBreathing() else viewModel.startBoxBreathing()
            },
            colors = ButtonDefaults.buttonColors(containerColor = if (isBreathingActive) AlertCrimson else MoonlitLavender),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isBreathingActive) "Stop Breathing Guide" else "Start Breathing Guide",
                color = MidnightIndigo,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun GroundingExerciseView(viewModel: MainViewModel) {
    val items by viewModel.groundingItems.collectAsState()
    val scrollState = rememberScrollState()

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Calm your senses by identifying things in your room:",
            style = MaterialTheme.typography.bodyMedium,
            color = StarLightText
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Guided inputs for 5, 4, 3, 2, 1 items
        val structures = listOf(
            Pair(0..4, "5 Things you can SEE (colors, shapes)"),
            Pair(5..8, "4 Things you can FEEL (textures, pressure)"),
            Pair(9..11, "3 Things you can HEAR (sounds outside/inside)"),
            Pair(12..13, "2 Things you can SMELL (scents, books, tea)"),
            Pair(14..14, "1 Thing you can TASTE (lingering tastes)")
        )

        structures.forEach { section ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(text = section.second, style = MaterialTheme.typography.labelLarge, color = WarmHealingGlow, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    section.first.forEach { idx ->
                        OutlinedTextField(
                            value = items[idx],
                            onValueChange = { viewModel.updateGroundingItem(idx, it) },
                            placeholder = { Text("Item ${idx - section.first.first + 1}", color = StarLightText) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MoonlitLavender,
                                unfocusedBorderColor = SoftDuskViolet,
                                focusedTextColor = PureCreamText,
                                unfocusedTextColor = PureCreamText
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { viewModel.resetGrounding() },
            colors = ButtonDefaults.buttonColors(containerColor = SoftDuskViolet),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Clear Grounding Inputs", color = PureCreamText)
        }
    }
}

@Composable
fun ColdWaterResetView(viewModel: MainViewModel) {
    val secondsLeft by viewModel.coldWaterSeconds.collectAsState()
    val isActive by viewModel.isColdWaterActive.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Cold Water Shock Therapy",
            style = MaterialTheme.typography.labelLarge,
            color = WarmHealingGlow
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Splashing very cold water on your face triggers the Mammalian Dive Reflex. This immediately drops your heart rate and halts intense emotional spirals.",
            style = MaterialTheme.typography.bodyMedium,
            color = StarLightText,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(DeepSpaceBlue)
                .border(2.dp, MoonlitLavender, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$secondsLeft",
                    style = MaterialTheme.typography.displayLarge,
                    color = PureCreamText,
                    fontWeight = FontWeight.Bold
                )
                Text(text = "seconds", style = MaterialTheme.typography.labelSmall, color = StarLightText)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (isActive) viewModel.stopColdWaterReset() else viewModel.startColdWaterReset()
            },
            colors = ButtonDefaults.buttonColors(containerColor = if (isActive) AlertCrimson else MoonlitLavender),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = if (isActive) "Cancel Timer" else "Splash Cold Water (Start 30s)",
                color = MidnightIndigo,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SoothingMusicView(viewModel: MainViewModel) {
    val isPlaying by viewModel.isMusicPlaying.collectAsState()
    val selectedFreq by viewModel.selectedFreq.collectAsState()

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Harmonic Ambient Drone",
            style = MaterialTheme.typography.labelLarge,
            color = WarmHealingGlow
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Listen to Solfeggio frequencies created live on your device's audio synthesiser. Perfect for box breathing or meditation.",
            style = MaterialTheme.typography.bodyMedium,
            color = StarLightText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Frequencies Picker
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                Pair(432.0, "432 Hz\n(Healing)"),
                Pair(528.0, "528 Hz\n(Miracle)"),
                Pair(396.0, "396 Hz\n(Fear Release)")
            ).forEach { freq ->
                val isSelected = selectedFreq == freq.first
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.setMusicFrequency(freq.first) },
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) MoonlitLavender else DeepSpaceBlue),
                    border = BorderStroke(1.dp, SoftDuskViolet)
                ) {
                    Text(
                        text = freq.second,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) MidnightIndigo else PureCreamText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        IconButton(
            onClick = { viewModel.toggleMusic() },
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (isPlaying) AlertCrimson else MoonlitLavender)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                contentDescription = "Play/Pause Synth",
                tint = MidnightIndigo,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isPlaying) "Synthesiser hum is active. Breathe." else "Synthesiser is idle.",
            style = MaterialTheme.typography.labelSmall,
            color = if (isPlaying) SoftGreen else StarLightText
        )
    }
}

@Composable
fun ProfessionalSessionsSection(
    viewModel: MainViewModel,
    onBookSession: (Professional) -> Unit,
    onWriteReview: (Professional) -> Unit
) {
    val professionals by viewModel.professionals.collectAsState()
    val appointments by viewModel.appointments.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("professionals_section"),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Support Sessions",
                style = MaterialTheme.typography.titleMedium,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Friendly, certified guides and counselors who are ready to support you.",
                style = MaterialTheme.typography.labelSmall,
                color = StarLightText
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Appointments active list
            if (appointments.isNotEmpty()) {
                Text(
                    text = "Your Scheduled Sessions",
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmHealingGlow,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                appointments.forEach { appt ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                        border = BorderStroke(1.dp, SoftDuskViolet.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MoonlitLavender, modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(appt.professionalName, style = MaterialTheme.typography.bodyMedium, color = PureCreamText, fontWeight = FontWeight.Bold)
                                Text("${appt.date} at ${appt.time}", style = MaterialTheme.typography.labelSmall, color = StarLightText)
                            }
                            IconButton(onClick = { viewModel.cancelSession(appt.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Cancel Appointment", tint = AlertCrimson)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Professionals Directory
            Text(
                text = "Certified Guides & Counselors Directory",
                style = MaterialTheme.typography.labelLarge,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            professionals.forEach { prof ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                    border = BorderStroke(1.dp, SoftDuskViolet)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = prof.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PureCreamText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = prof.specialty,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoonlitLavender,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // Star Rating
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = WarmHealingGlow, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = String.format("%.1f", prof.rating),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureCreamText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = " (${prof.ratingCount})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarLightText
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = prof.credentials,
                            style = MaterialTheme.typography.labelSmall,
                            color = StarLightText
                        )
                        Text(
                            text = prof.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarLightText,
                            modifier = Modifier.padding(top = 4.dp),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Actions
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onBookSession(prof) },
                                colors = ButtonDefaults.buttonColors(containerColor = MoonlitLavender),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Book Slot", color = MidnightIndigo, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onWriteReview(prof) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureCreamText),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, SoftDuskViolet),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Add Review")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KnowledgeHubSection(viewModel: MainViewModel) {
    val resources by viewModel.knowledgeResources.collectAsState()
    var expandedResourceId by remember { mutableStateOf<Int?>(null) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("knowledge_hub_section"),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Curated Knowledge Hub",
                style = MaterialTheme.typography.titleMedium,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Clinician-approved books & therapeutic guides",
                style = MaterialTheme.typography.labelSmall,
                color = StarLightText
            )

            Spacer(modifier = Modifier.height(12.dp))

            resources.forEach { resource ->
                val isExpanded = expandedResourceId == resource.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                    border = BorderStroke(1.dp, if (isExpanded) MoonlitLavender else SoftDuskViolet)
                ) {
                    Column(
                        modifier = Modifier
                            .clickable { expandedResourceId = if (isExpanded) null else resource.id }
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = resource.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = PureCreamText,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "By ${resource.author} • ${resource.type}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StarLightText
                                )
                            }
                            Text(
                                text = if (isExpanded) "▲" else "▼",
                                color = MoonlitLavender,
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        // Category tag
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(SoftDuskViolet.copy(alpha = 0.4f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(resource.category, style = MaterialTheme.typography.labelSmall, color = MoonlitLavender)
                        }

                        // Collapsible detailed content
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = SoftDuskViolet.copy(alpha = 0.5f))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = resource.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PureCreamText,
                                    lineHeight = 22.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyRoutineSection(viewModel: MainViewModel) {
    val todayCheckIn by viewModel.todayCheckIn.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("daily_routine_section"),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Daily Routine & Mood Tracker",
                style = MaterialTheme.typography.titleMedium,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Track your wellness goals & psychiatrist-approved routine",
                style = MaterialTheme.typography.labelSmall,
                color = StarLightText
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Mood rating selection slider/buttons
            Text(
                text = "How is your mood today?",
                style = MaterialTheme.typography.labelLarge,
                color = WarmHealingGlow,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val moods = listOf(
                    Pair(1, "😢"),
                    Pair(2, "😕"),
                    Pair(3, "😐"),
                    Pair(4, "🙂"),
                    Pair(5, "😁")
                )
                moods.forEach { mood ->
                    val isSelected = todayCheckIn?.mood == mood.first
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) MoonlitLavender else DeepSpaceBlue)
                            .border(1.dp, if (isSelected) MoonlitLavender else SoftDuskViolet, CircleShape)
                            .clickable { viewModel.saveMood(mood.first) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = mood.second, fontSize = 24.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Psychiatry routine checklist
            Text(
                text = "Psychiatric Daily Routine Checklist",
                style = MaterialTheme.typography.labelLarge,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            val routineItems = listOf(
                Triple("mindfulness", "Morning Mindfulness (5-10 min relaxation)", todayCheckIn?.morningMindfulness ?: false),
                Triple("walk", "15-minute physical walk in green light", todayCheckIn?.walk15Min ?: false),
                Triple("gratitude", "Express Gratitude (Write/Say 3 things)", todayCheckIn?.expressGratitude ?: false),
                Triple("screen", "Limit screen usage 1 hour before sleeping", todayCheckIn?.limitScreenTime ?: false),
                Triple("sleep", "Early restful sleep (before 11 PM)", todayCheckIn?.earlySleep ?: false)
            )

            routineItems.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (item.third) SoftGreen.copy(alpha = 0.1f) else Color.Transparent)
                        .clickable { viewModel.toggleRoutineItem(item.first) }
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (item.third) SoftGreen else SoftDuskViolet.copy(alpha = 0.4f),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.second,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (item.third) PureCreamText else StarLightText,
                        fontWeight = if (item.third) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

@Composable
fun StorygoerQuizSection(
    viewModel: MainViewModel,
    isStorygoer: Boolean,
    isApproved: Boolean
) {
    val quizFinished by viewModel.quizFinished.collectAsState()
    val quizIndex by viewModel.quizQuestionIndex.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val selectedOption by viewModel.quizSelectedOption.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("storygoer_quiz_section"),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Volunteer Storygoer Onboarding",
                style = MaterialTheme.typography.titleMedium,
                color = PureCreamText,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Empathy qualification check for registered listeners",
                style = MaterialTheme.typography.labelSmall,
                color = StarLightText
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (!isStorygoer) {
                Text(
                    text = "This onboarding check is specifically for registered 'Storygoer' listeners. Your current registered profile role is different. Register/Sign out to apply as an empathetic listener.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarLightText
                )
            } else if (isApproved) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(SoftGreen.copy(alpha = 0.15f))
                        .border(1.dp, SoftGreen, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Approved", tint = SoftGreen, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "QUALIFIED LISTENER STATUS",
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "You are approved as an active, verified listener. Thank you for your empathy and dedication to healing hearts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureCreamText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            } else if (quizFinished) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Quiz Finished!",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureCreamText
                    )
                    Text(
                        text = "Score: $score / 20",
                        style = MaterialTheme.typography.displayMedium,
                        color = if (score >= 15) SoftGreen else AlertCrimson,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (score >= 15) "Excellent! You qualify as an empathetic volunteer Storygoer." else "You did not score the minimum 15/20. Please reflect on active listening values and retry the quiz.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = StarLightText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.resetQuiz() },
                        colors = ButtonDefaults.buttonColors(containerColor = MoonlitLavender)
                    ) {
                        Text("Retry Qualification", color = MidnightIndigo)
                    }
                }
            } else {
                val q = viewModel.quizQuestions[quizIndex]
                Column {
                    Text(
                        text = "Question ${quizIndex + 1} of 20",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonlitLavender,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = q.question,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureCreamText,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    q.options.forEachIndexed { optIdx, opt ->
                        val isSelected = selectedOption == optIdx
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.answerQuizQuestion(optIdx) },
                            colors = CardDefaults.cardColors(containerColor = if (isSelected) MoonlitLavender else DeepSpaceBlue),
                            border = BorderStroke(1.dp, SoftDuskViolet)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSelected) MidnightIndigo else PureCreamText,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        enabled = selectedOption != null,
                        colors = ButtonDefaults.buttonColors(containerColor = MoonlitLavender),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Submit & Next", color = MidnightIndigo, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CrisisHelplinesSection(context: android.content.Context) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("crisis_section"),
        colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, SoftDuskViolet)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = "Crisis", tint = AlertCrimson, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "24/7 Crisis Support & Helplines",
                        style = MaterialTheme.typography.titleMedium,
                        color = PureCreamText,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Immediate assistance. Tap helpline to dial directly.",
                        style = MaterialTheme.typography.labelSmall,
                        color = StarLightText
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val helplines = listOf(
                Triple("Emergency Police / Medical", "999", "National Emergency Line"),
                Triple("Kaan Pete Roi", "09612-119911", "Emotional Support & Suicide Prevention"),
                Triple("Befrienders Bangladesh", "09611-677777", "Suicide Prevention & Deep Distress Helpline")
            )

            helplines.forEach { line ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${line.second}"))
                            context.startActivity(intent)
                        },
                    colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
                    border = BorderStroke(1.dp, SoftDuskViolet.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = line.first, style = MaterialTheme.typography.bodyLarge, color = PureCreamText, fontWeight = FontWeight.Bold)
                            Text(text = line.third, style = MaterialTheme.typography.labelSmall, color = StarLightText)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(AlertCrimson.copy(alpha = 0.15f))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Phone, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(line.second, style = MaterialTheme.typography.labelLarge, color = AlertCrimson, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Disclaimer: Heal Me provides peer support, AI comfort companion Luna, and directory listings. We do NOT provide clinical medical diagnostics, medication prescriptions, or crisis counseling. If you are experiencing a life-threatening emergency, please dial 999 or call the crisis centers immediately.",
                style = MaterialTheme.typography.bodySmall,
                color = StarLightText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

// --- POPUP DIALOGS ---

@Composable
fun BookingDialog(
    professional: Professional,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var dateText by remember { mutableStateOf("") }
    var timeText by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            border = BorderStroke(1.dp, SoftDuskViolet),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Book Session",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureCreamText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "With ${professional.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlitLavender
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("Select Date") },
                    placeholder = { Text("e.g. 2026-06-30") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoonlitLavender,
                        unfocusedBorderColor = SoftDuskViolet,
                        focusedTextColor = PureCreamText,
                        unfocusedTextColor = PureCreamText
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = timeText,
                    onValueChange = { timeText = it },
                    label = { Text("Select Time") },
                    placeholder = { Text("e.g. 04:30 PM") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoonlitLavender,
                        unfocusedBorderColor = SoftDuskViolet,
                        focusedTextColor = PureCreamText,
                        unfocusedTextColor = PureCreamText
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = notesText,
                    onValueChange = { notesText = it },
                    label = { Text("Problem Summary / Notes") },
                    placeholder = { Text("Brief details for clinician") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoonlitLavender,
                        unfocusedBorderColor = SoftDuskViolet,
                        focusedTextColor = PureCreamText,
                        unfocusedTextColor = PureCreamText
                    )
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = StarLightText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (dateText.isNotEmpty() && timeText.isNotEmpty()) {
                                onConfirm(dateText, timeText, notesText)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MoonlitLavender)
                    ) {
                        Text("Confirm Appointment", color = MidnightIndigo)
                    }
                }
            }
        }
    }
}

@Composable
fun ReviewDialog(
    professional: Professional,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var rating by remember { mutableStateOf(5) }
    var commentText by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            border = BorderStroke(1.dp, SoftDuskViolet),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Submit Review",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureCreamText,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "For ${professional.name}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MoonlitLavender
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Stars rating select row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    for (i in 1..5) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = if (i <= rating) WarmHealingGlow else SoftDuskViolet,
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { rating = i }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = commentText,
                    onValueChange = { commentText = it },
                    label = { Text("Comment / Feeback") },
                    placeholder = { Text("Write your honest experience...") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MoonlitLavender,
                        unfocusedBorderColor = SoftDuskViolet,
                        focusedTextColor = PureCreamText,
                        unfocusedTextColor = PureCreamText
                    ),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel", color = StarLightText)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(rating, commentText) },
                        colors = ButtonDefaults.buttonColors(containerColor = MoonlitLavender)
                    ) {
                        Text("Submit Review", color = MidnightIndigo)
                    }
                }
            }
        }
    }
}

@Composable
fun TrustPrivacyDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = DeepPurpleGrey),
            border = BorderStroke(1.dp, SoftDuskViolet),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Trust, Security & Privacy",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureCreamText,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                val policies = listOf(
                    Pair("NID & Document Privacy", "All National Identification (NID) numbers, birth certificates, and professional credentials uploaded during onboarding are saved strictly to the local SQLite Room database on this device. We do NOT sync or sell your credentials to any third-party marketing, analytics, or clinical systems."),
                    Pair("Luna Conversational Integrity", "Your dialogues with Luna, the AI companion, are entirely ephemeral. Luna's chat memory is stored dynamically in volatile RAM memory during an active app session to support conversational context, and is completely wiped clean when you clear the chat, sign out, or close the application."),
                    Pair("Verified Reviews & Ratings", "All rating scores are mathematically validated to reside strictly in the 1 to 5 range, protecting directories from fake/skewed review metrics. Professional certificate checks are physically or digitally validated before providers are added to listings."),
                    Pair("Helplines Compliance", "Helpline directories are curated and compliant with direct telecommunications protocols, allowing fast offline dialing interfaces for critical support triggers.")
                )

                policies.forEach { policy ->
                    Column(modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(text = policy.first, style = MaterialTheme.typography.labelLarge, color = WarmHealingGlow, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = policy.second, style = MaterialTheme.typography.bodyMedium, color = StarLightText, lineHeight = 20.sp)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = MoonlitLavender),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Privacy Notice", color = MidnightIndigo)
                }
            }
        }
    }
}

@Composable
fun LogoSelectionDialog(
    currentLogoIndex: Int,
    onDismiss: () -> Unit,
    onLogoSelected: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = DeepSpaceBlue),
            border = BorderStroke(2.dp, SoftDuskViolet),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Customize App Logo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = PureCreamText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Select a visual preset to adapt your Heal Me app logo and accent theme colors instantly.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarLightText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                )

                AppLogoPresets.forEach { preset ->
                    val isSelected = currentLogoIndex == preset.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable { onLogoSelected(preset.id) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) preset.accentColor.copy(alpha = 0.15f) else DeepPurpleGrey
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) preset.accentColor else SoftDuskViolet
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(preset.accentColor.copy(alpha = 0.2f))
                                    .border(1.5.dp, preset.accentColor, RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(preset.symbol, style = MaterialTheme.typography.titleLarge)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) preset.accentColor else PureCreamText
                                )
                                Text(
                                    text = preset.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarLightText
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AppLogoPresets.getOrElse(currentLogoIndex) { AppLogoPresets[0] }.accentColor
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Close", color = MidnightIndigo, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
