package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.api.QuizQuestion
import com.example.data.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ChatMessage
import com.example.viewmodel.StudyViewModel
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.Date
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// --- NAVIGATION TABS ---
enum class StudyTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Filled.Home),
    AI_CHAT("AI Coach", Icons.Filled.SmartToy),
    TOOLS("Tools", Icons.Filled.FolderZip),
    QUIZ("Quiz", Icons.Filled.Quiz),
    PLANNER("Planner", Icons.Filled.CalendarMonth),
    STATS("Analytics", Icons.Filled.BarChart)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyApp(viewModel: StudyViewModel) {
    val isLoggedIn by viewModel.isUserLoggedIn.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.currentThemeDark.collectAsStateWithLifecycle()

    MyApplicationTheme(darkTheme = isDarkTheme) {
        if (!isLoggedIn) {
            LoginScreen(onLoginSuccess = { email, name ->
                viewModel.login(email, name)
            })
        } else {
            MainAppFrame(viewModel)
        }
    }
}

// --- ONBOARDING / LOGIN SCREEN ---
@Composable
fun LoginScreen(onLoginSuccess: (String, String) -> Unit) {
    var email by remember { mutableStateOf("jayeshsaini511@gmail.com") }
    var name by remember { mutableStateOf("Jayesh Saini") }
    var errorMessage by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // App Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.School,
                    contentDescription = "StudyGO Logo",
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "StudyGO AI",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                fontFamily = FontFamily.SansSerif
            )
            Text(
                text = "Your Modern AI-Powered Study Coach",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Form Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "Sign In / Join StudyGO",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Your Name") },
                        leadingIcon = { Icon(Icons.Default.Person, "Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_name_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        leadingIcon = { Icon(Icons.Default.Email, "Email") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("login_email_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    if (errorMessage.isNotEmpty()) {
                        Text(
                            text = errorMessage,
                            color = Color.Red,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (email.trim().isEmpty() || name.trim().isEmpty()) {
                                errorMessage = "Please enter both name and email"
                            } else {
                                onLoginSuccess(email, name)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("login_submit_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Get Started Offline / Mock Sync", fontWeight = FontWeight.SemiBold)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Mock Google Login
                    OutlinedButton(
                        onClick = {
                            onLoginSuccess("jayeshsaini511@gmail.com", "Jayesh Saini (Google)")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("google_login_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.Transparent)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cloud,
                                contentDescription = "Google Icon",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Continue with Google", color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}

// --- MAIN APPLICATION LAYOUT CONTAINER ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppFrame(viewModel: StudyViewModel) {
    var selectedTab by remember { mutableStateOf(StudyTab.HOME) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showPremiumDialog by remember { mutableStateOf(false) }

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isDarkTheme by viewModel.currentThemeDark.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    ),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "S",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "STUDYGO AI",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = com.example.ui.theme.SlateGray,
                                    letterSpacing = 1.5.sp
                                )
                                if (userProfile?.isPremium == true) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = Color(0xFFFFB300),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "PRO",
                                            color = Color.Black,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Hi, ${userProfile?.name?.substringBefore(" ") ?: "Sarah"}!",
                                fontWeight = FontWeight.Bold,
                                fontSize = 17.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    // Streak Display
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(com.example.ui.theme.StreakOrangeBg)
                            .border(1.dp, com.example.ui.theme.StreakOrange.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .clickable { showPremiumDialog = true }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔥 ${userProfile?.streak ?: 0}",
                            fontWeight = FontWeight.Bold,
                            color = com.example.ui.theme.StreakOrange,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Dark Mode Toggle
                    IconButton(onClick = { viewModel.toggleTheme() }) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                            contentDescription = "Toggle Theme"
                        )
                    }

                    // Admin Button
                    IconButton(onClick = { showAdminDialog = true }) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = "Admin Panel", tint = MaterialTheme.colorScheme.primary)
                    }

                    // Profile Clickable
                    IconButton(onClick = { showProfileDialog = true }) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", modifier = Modifier.size(30.dp))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                windowInsets = WindowInsets.navigationBars
            ) {
                StudyTab.values().forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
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
            when (selectedTab) {
                StudyTab.HOME -> HomeScreen(
                    viewModel,
                    onUpgradeClick = { showPremiumDialog = true },
                    onNavigateToTab = { selectedTab = it }
                )
                StudyTab.AI_CHAT -> AiAssistantScreen(viewModel)
                StudyTab.TOOLS -> StudyToolsScreen(viewModel)
                StudyTab.QUIZ -> QuizScreenView(viewModel)
                StudyTab.PLANNER -> StudyPlannerScreen(viewModel)
                StudyTab.STATS -> StatsScreen(viewModel)
            }
        }
    }

    // --- DIALOGS FOR PROFILE, PREMIUM, ADMIN ---

    if (showProfileDialog) {
        ProfileDialog(viewModel, onDismiss = { showProfileDialog = false })
    }

    if (showAdminDialog) {
        AdminPanelDialog(viewModel, onDismiss = { showAdminDialog = false })
    }

    if (showPremiumDialog) {
        PremiumDialog(viewModel, onDismiss = { showPremiumDialog = false })
    }
}

// --- TAB 1: HOME SCREEN (DASHBOARD) ---
@Composable
fun HomeScreen(
    viewModel: StudyViewModel,
    onUpgradeClick: () -> Unit,
    onNavigateToTab: (StudyTab) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val studySessions by viewModel.studySessions.collectAsStateWithLifecycle()

    var showAddSubjectDialog by remember { mutableStateOf(false) }

    // Aggregate today's study minutes
    val todayDate = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
    val todayMinutes = studySessions.filter { it.date == todayDate }.sumOf { it.durationMinutes }
    val dailyGoalMinutes = 120 // mock goal
    val progressPercent = (todayMinutes.toFloat() / dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Daily Progress & Weekly Analytics Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, com.example.ui.theme.SlateLight)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = "Daily Progress",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val currentHours = String.format(Locale.US, "%.1fh", todayMinutes.toFloat() / 60f)
                            Text(
                                text = "$currentHours / 2.0h Goal",
                                fontSize = 13.sp,
                                color = com.example.ui.theme.SlateGray,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text(
                            text = "${(progressPercent * 100).toInt()}%",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Sleek horizontal progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressPercent)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Weekly column bar charts
                    val days = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
                    val calendar = Calendar.getInstance()
                    val rawDay = calendar.get(Calendar.DAY_OF_WEEK)
                    val todayIndex = when (rawDay) {
                        Calendar.MONDAY -> 0
                        Calendar.TUESDAY -> 1
                        Calendar.WEDNESDAY -> 2
                        Calendar.THURSDAY -> 3
                        Calendar.FRIDAY -> 4
                        Calendar.SATURDAY -> 5
                        Calendar.SUNDAY -> 6
                        else -> 2
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        days.forEachIndexed { index, day ->
                            val isToday = index == todayIndex
                            val barHeightFactor = when (index) {
                                todayIndex -> progressPercent
                                0 -> 0.45f
                                1 -> 0.80f
                                2 -> 0.65f
                                3 -> 0.30f
                                4 -> 0.70f
                                5 -> 0.50f
                                6 -> 0.20f
                                else -> 0.5f
                            }.coerceIn(0.08f, 1f)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(28.dp)
                                        .height(44.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))
                                        .padding(2.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .fillMaxHeight(barHeightFactor)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                if (isToday) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                            )
                                    )
                                }

                                Text(
                                    text = day,
                                    fontSize = 10.sp,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else com.example.ui.theme.SlateGray
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. AI Study Assistant Quick Access Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clickable { onNavigateToTab(StudyTab.AI_CHAT) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawBehind {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = 90.dp.toPx(),
                                center = Offset(size.width + 10.dp.toPx(), size.height + 10.dp.toPx())
                            )
                            drawCircle(
                                color = Color.White.copy(alpha = 0.05f),
                                radius = 40.dp.toPx(),
                                center = Offset(size.width - 60.dp.toPx(), 40.dp.toPx())
                            )
                        }
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1.3f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "AI Study Assistant",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Ask me anything about Biology, write summaries, or solve math homework issues instantly.",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                lineHeight = 16.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = { onNavigateToTab(StudyTab.AI_CHAT) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "Ask Coach",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 3. Subjects Section
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Subjects (${subjects.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = { showAddSubjectDialog = true }) {
                        Icon(Icons.Default.Add, "Add Subject", tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(subjects) { subject ->
                        val subColor = remember(subject.colorHex) {
                            try {
                                Color(android.graphics.Color.parseColor(subject.colorHex))
                            } catch (e: Exception) {
                                Color(0xFF2563EB)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .width(120.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(subColor.copy(alpha = 0.08f))
                                .border(1.dp, subColor.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .clickable { /* Filter or view details */ }
                                .padding(12.dp)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(subColor, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = when (subject.iconName) {
                                            "calculate" -> Icons.Default.Calculate
                                            "bolt" -> Icons.Default.Bolt
                                            "science" -> Icons.Default.Science
                                            "favorite" -> Icons.Default.Favorite
                                            "book" -> Icons.Default.Book
                                            "code" -> Icons.Default.Code
                                            else -> Icons.Default.AutoStories
                                        },
                                        contentDescription = subject.name,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = subject.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "StudyGO Track",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Today's Study Tasks Checklist Section (Sleek upcoming card pattern)
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Upcoming Checklist",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val todayTasks = tasks.filter { it.date == todayDate }
                if (todayTasks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎉 Zero tasks left for today! Add some in Planner.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        todayTasks.forEach { task ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.toggleTaskCompletion(task) },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, com.example.ui.theme.SlateLight)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Soft-colored status container
                                    val (boxBg, iconTint) = if (task.isCompleted) {
                                        com.example.ui.theme.SuccessGreenBg to com.example.ui.theme.SuccessGreen
                                    } else {
                                        com.example.ui.theme.HighlightPurpleBg to com.example.ui.theme.HighlightPurple
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(boxBg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.Assignment,
                                            contentDescription = "Status",
                                            tint = iconTint,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (task.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f) else MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${task.subjectName} • ${task.time}",
                                            fontSize = 11.sp,
                                            color = com.example.ui.theme.SlateGray,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    // Complete indicator & Delete
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = task.isCompleted,
                                            onCheckedChange = { viewModel.toggleTaskCompletion(task) },
                                            colors = CheckboxDefaults.colors(
                                                checkedColor = com.example.ui.theme.SuccessGreen,
                                                uncheckedColor = com.example.ui.theme.SlateGray
                                            )
                                        )
                                        IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                tint = com.example.ui.theme.ErrorRed.copy(alpha = 0.8f),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSubjectDialog) {
        AddSubjectDialog(viewModel, onDismiss = { showAddSubjectDialog = false })
    }
}

@Composable
fun AddSubjectDialog(viewModel: StudyViewModel, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var colorHex by remember { mutableStateOf("#2196F3") }
    var iconName by remember { mutableStateOf("calculate") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add New Subject") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Subject Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pick Icon", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val icons = listOf("calculate", "bolt", "science", "favorite", "book", "code")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    icons.forEach { icon ->
                        val isSel = iconName == icon
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSel) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.4f))
                                .clickable { iconName = icon },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (icon) {
                                    "calculate" -> Icons.Default.Calculate
                                    "bolt" -> Icons.Default.Bolt
                                    "science" -> Icons.Default.Science
                                    "favorite" -> Icons.Default.Favorite
                                    "book" -> Icons.Default.Book
                                    else -> Icons.Default.Code
                                },
                                contentDescription = icon,
                                tint = if (isSel) Color.White else Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Text("Pick Color", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                val colors = listOf("#2196F3", "#FFC107", "#9C27B0", "#4CAF50", "#E91E63", "#00BCD4")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    colors.forEach { col ->
                        val isSel = colorHex == col
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color(android.graphics.Color.parseColor(col)))
                                .border(
                                    width = if (isSel) 3.dp else 0.dp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    shape = CircleShape
                                )
                                .clickable { colorHex = col }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotEmpty()) {
                        viewModel.addSubject(name, iconName, colorHex)
                        onDismiss()
                    }
                }
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// --- TAB 2: AI ASSISTANT / CHATBOT SCREEN ---
@Composable
fun AiAssistantScreen(viewModel: StudyViewModel) {
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isChatLoading by viewModel.isChatLoading.collectAsStateWithLifecycle()

    val explainResult by viewModel.explainTopicResult.collectAsStateWithLifecycle()
    val isExplaining by viewModel.isExplaining.collectAsStateWithLifecycle()

    val numericalResult by viewModel.numericalResult.collectAsStateWithLifecycle()
    val isSolving by viewModel.isSolving.collectAsStateWithLifecycle()

    val generatedCards by viewModel.generatedFlashcards.collectAsStateWithLifecycle()
    val isGeneratingCards by viewModel.isGeneratingCards.collectAsStateWithLifecycle()

    var activeSubPane by remember { mutableStateOf("chat") } // chat, explain, solve, cards

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Navigation Pill Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { activeSubPane = "chat" },
                label = { Text("AI Tutor Chat") },
                leadingIcon = { Icon(Icons.Default.Chat, "Chat", modifier = Modifier.size(16.dp)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (activeSubPane == "chat") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                )
            )
            AssistChip(
                onClick = { activeSubPane = "explain" },
                label = { Text("Topic Explainer") },
                leadingIcon = { Icon(Icons.Default.AutoStories, "Explain", modifier = Modifier.size(16.dp)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (activeSubPane == "explain") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                )
            )
            AssistChip(
                onClick = { activeSubPane = "solve" },
                label = { Text("Numerical Solver") },
                leadingIcon = { Icon(Icons.Default.Calculate, "Solve", modifier = Modifier.size(16.dp)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (activeSubPane == "solve") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                )
            )
            AssistChip(
                onClick = { activeSubPane = "cards" },
                label = { Text("Flashcard Builder") },
                leadingIcon = { Icon(Icons.Default.Style, "Flashcards", modifier = Modifier.size(16.dp)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (activeSubPane == "cards") MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent
                )
            )
        }

        Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.08f))

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (activeSubPane) {
                "chat" -> AiChatTab(chatMessages, isChatLoading, onSendMessage = { viewModel.sendChatMessage(it) }, onClear = { viewModel.clearChat() })
                "explain" -> TopicExplainerTab(explainResult, isExplaining, onExplain = { viewModel.explainTopicStepByStep(it) })
                "solve" -> NumericalSolverTab(numericalResult, isSolving, onSolve = { viewModel.solveNumericalProblem(it) })
                "cards" -> FlashcardBuilderTab(generatedCards, isGeneratingCards, onGenerate = { viewModel.generateFlashcards(it) })
            }
        }
    }
}

@Composable
fun AiChatTab(
    chatMessages: List<ChatMessage>,
    isChatLoading: Boolean,
    onSendMessage: (String) -> Unit,
    onClear: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val listState = rememberScrollState()

    LaunchedEffect(chatMessages.size) {
        listState.animateScrollTo(listState.maxValue)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Active Conversation", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            TextButton(onClick = onClear) {
                Icon(Icons.Default.DeleteSweep, "Clear Chat", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear", fontSize = 12.sp)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(listState)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (chatMessages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 80.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.SmartToy,
                            "AI Robot",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            modifier = Modifier.size(72.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "StudyGO AI Smart Bot",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                        Text(
                            "Ask me complex study questions, homework, summaries, or formulae!",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 4.dp)
                        )
                    }
                }
            } else {
                chatMessages.forEach { msg ->
                    val isAi = msg.sender == "ai"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isAi) Arrangement.Start else Arrangement.End
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isAi) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary
                            ),
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isAi) 4.dp else 16.dp,
                                bottomEnd = if (isAi) 16.dp else 4.dp
                            ),
                            border = if (isAi) BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.4f)) else null,
                            modifier = Modifier.widthIn(max = 280.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    fontSize = 14.sp,
                                    color = if (isAi) MaterialTheme.colorScheme.onSurface else Color.White
                                )
                            }
                        }
                    }
                }
            }

            if (isChatLoading) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI is generating explanation...", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Ask study questions...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_chat_input"),
                shape = RoundedCornerShape(24.dp),
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (text.trim().isNotEmpty()) {
                        onSendMessage(text)
                        text = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                    .testTag("send_ai_chat_button")
            ) {
                Icon(Icons.Filled.Send, "Send", tint = Color.White, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun TopicExplainerTab(
    explainResult: String?,
    isExplaining: Boolean,
    onExplain: (String) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("StudyGO step-by-step Topic Explainer", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    placeholder = { Text("e.g. Theory of Relativity, Photosynthesis, Quadratic Equations") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { if (topic.isNotEmpty()) onExplain(topic) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Deconstruct Step-by-Step", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (isExplaining) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Deconstructing topic using StudyGO AI...", fontSize = 13.sp, color = Color.Gray)
                }
            }
        }

        explainResult?.let { result ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("AI Explainer Notes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(result, fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun NumericalSolverTab(
    numericalResult: String?,
    isSolving: Boolean,
    onSolve: (String) -> Unit
) {
    var problem by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(1.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Solve Science & Math Numericals", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = problem,
                    onValueChange = { problem = it },
                    placeholder = { Text("e.g. A ball is thrown vertically upwards with a velocity of 20 m/s. Calculate maximum height.") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { if (problem.isNotEmpty()) onSolve(problem) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Calculate Formulas & Steps", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (isSolving) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Solving equations & parameters...", fontSize = 13.sp, color = Color.Gray)
                }
            }
        }

        numericalResult?.let { result ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Step-by-Step AI Solution", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(result, fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

@Composable
fun FlashcardBuilderTab(
    generatedCards: List<Pair<String, String>>,
    isGeneratingCards: Boolean,
    onGenerate: (String) -> Unit
) {
    var topic by remember { mutableStateOf("") }
    var currentCardIndex by remember { mutableStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // Flip Animation Parameter
    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 400),
        label = "CardFlip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("AI Auto Flashcard Builder", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    placeholder = { Text("e.g. Human Organ Systems, French Revolution") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (topic.isNotEmpty()) {
                            onGenerate(topic)
                            currentCardIndex = 0
                            isFlipped = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Generate 5 Smart Flashcards", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (isGeneratingCards) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Synthesizing questions & answers...", fontSize = 13.sp, color = Color.Gray)
                }
            }
        }

        if (generatedCards.isNotEmpty()) {
            val activePair = generatedCards.getOrNull(currentCardIndex)
            if (activePair != null) {
                Text(
                    text = "Card ${currentCardIndex + 1} of ${generatedCards.size}",
                    fontSize = 13.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                // 3D Styled Flipping Card Container
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12 * density
                        }
                        .clickable { isFlipped = !isFlipped },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isFlipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(4.dp),
                    border = if (!isFlipped) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)) else null
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Prevent upside-down reading of text during flip
                        val showText = if (rotation <= 90f) activePair.first else activePair.second
                        val isBack = rotation > 90f

                        Text(
                            text = showText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBack) Color.White else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.graphicsLayer {
                                if (isBack) rotationY = 180f
                            }
                        )

                        // Bottom Flip Tip
                        Text(
                            text = if (isBack) "Tap to see Question" else "Tap to see Answer",
                            fontSize = 11.sp,
                            color = if (isBack) Color.White.copy(alpha = 0.7f) else Color.Gray,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .graphicsLayer { if (isBack) rotationY = 180f }
                        )
                    }
                }

                // Controls row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (currentCardIndex > 0) {
                                currentCardIndex--
                                isFlipped = false
                            }
                        },
                        enabled = currentCardIndex > 0
                    ) {
                        Icon(Icons.Default.ArrowBackIos, "Back")
                    }

                    TextButton(onClick = { isFlipped = !isFlipped }) {
                        Icon(Icons.Default.Flip, "Flip")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Flip Card")
                    }

                    IconButton(
                        onClick = {
                            if (currentCardIndex < generatedCards.size - 1) {
                                currentCardIndex++
                                isFlipped = false
                            }
                        },
                        enabled = currentCardIndex < generatedCards.size - 1
                    ) {
                        Icon(Icons.Default.ArrowForwardIos, "Next")
                    }
                }
            }
        }
    }
}

// --- TAB 3: STUDY TOOLS (OCR / EXTRACTOR / BOOKMARKS) ---
@Composable
fun StudyToolsScreen(viewModel: StudyViewModel) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val isExtracting by viewModel.isExtractingText.collectAsStateWithLifecycle()
    val extractedSummary by viewModel.extractedNoteSummary.collectAsStateWithLifecycle()

    var noteTitle by remember { mutableStateOf("") }
    var noteContent by remember { mutableStateOf("") }
    var noteSearchQuery by remember { mutableStateOf("") }
    var selectedNoteDetail by remember { mutableStateOf<StudyNote?>(null) }
    var showUploadWizard by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        // Search & Filter
        OutlinedTextField(
            value = noteSearchQuery,
            onValueChange = { noteSearchQuery = it },
            placeholder = { Text("Search inside uploaded notes...") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            leadingIcon = { Icon(Icons.Default.Search, "Search") },
            trailingIcon = {
                if (noteSearchQuery.isNotEmpty()) {
                    IconButton(onClick = { noteSearchQuery = "" }) {
                        Icon(Icons.Default.Close, "Clear")
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Actions Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("My Study Vault (${notes.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Button(
                onClick = { showUploadWizard = true },
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.UploadFile, "Upload", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("New Upload")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Notes List
        val filteredNotes = notes.filter {
            it.title.contains(noteSearchQuery, ignoreCase = true) ||
            it.content.contains(noteSearchQuery, ignoreCase = true) ||
            it.summary.contains(noteSearchQuery, ignoreCase = true)
        }

        if (filteredNotes.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FolderOpen, "Empty Vault", modifier = Modifier.size(64.dp), tint = Color.LightGray)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("No notes found in study vault.", color = Color.Gray, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredNotes) { note ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedNoteDetail = note },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (note.fileType == "Image/PDF") Icons.Default.PictureAsPdf else Icons.Default.Description,
                                contentDescription = "Type",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(note.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (note.summary.isNotEmpty()) note.summary.take(80) + "..." else "Review details inside.",
                                    fontSize = 11.sp,
                                    color = Color.Gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Bookmark Toggle
                            IconButton(onClick = { viewModel.toggleNoteBookmark(note) }) {
                                Icon(
                                    imageVector = if (note.isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = if (note.isBookmarked) Color(0xFFFFB300) else Color.Gray
                                )
                            }

                            // Delete Action
                            IconButton(onClick = { viewModel.deleteNote(note.id) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    // Wizard Upload Dialog
    if (showUploadWizard) {
        AlertDialog(
            onDismissRequest = { showUploadWizard = false },
            title = { Text("Upload Study Document / Text") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Select a demo study file or paste your custom notes. StudyGO AI automatically extracts headers, definitions, formulas, and synthesizes short summary revisions.", fontSize = 12.sp, color = Color.Gray)

                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("Document / Note Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = noteContent,
                        onValueChange = { noteContent = it },
                        label = { Text("Paste Text or Simulated PDF content") },
                        placeholder = { Text("e.g. Chapter 4 Thermodynamics explains heat flows, energy conservation laws, entropy increments...") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4
                    )

                    // Quick seeding templates
                    Text("Demo Presets:", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val templates = listOf(
                            "Thermodynamics" to "Thermodynamics deals with heat, work, and temperature. First Law says energy cannot be created or destroyed. Entropy increases in spontaneous processes.",
                            "Mendel's Laws" to "Gregor Mendel proposed laws of inheritance: Law of Segregation, Law of Dominance, and Law of Independent Assortment based on pea plant experiments.",
                            "Calculus Limits" to "A limit is the value that a function approaches as the input approaches some value. Continuous functions have equal limits and direct values."
                        )
                        items(templates) { template ->
                            AssistChip(
                                onClick = {
                                    noteTitle = template.first
                                    noteContent = template.second
                                },
                                label = { Text(template.first, fontSize = 11.sp) }
                            )
                        }
                    }

                    if (isExtracting) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("AI text OCR & Summarizer processing...", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (noteTitle.isNotEmpty() && noteContent.isNotEmpty()) {
                            viewModel.uploadAndExtractNotes(noteTitle, noteContent, false)
                            showUploadWizard = false
                            noteTitle = ""
                            noteContent = ""
                        }
                    }
                ) {
                    Text("Analyze & Vault")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUploadWizard = false }) { Text("Cancel") }
            }
        )
    }

    // Detail note modal
    selectedNoteDetail?.let { note ->
        AlertDialog(
            onDismissRequest = { selectedNoteDetail = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Book, "Note", tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(note.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Extracted Raw Note:", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Surface(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(note.content, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("AI Auto-Summary Revision:", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    Surface(
                        color = Color(0xFF4CAF50).copy(alpha = 0.08f),
                        border = BorderStroke(1.dp, Color(0xFF4CAF50).copy(alpha = 0.2f)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(note.summary, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = { selectedNoteDetail = null }) { Text("Close") }
            }
        )
    }
}

// --- TAB 4: QUIZ AND TIMED MOCK TESTS ENGINE ---
@Composable
fun QuizScreenView(viewModel: StudyViewModel) {
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val activeQuestions by viewModel.activeQuizQuestions.collectAsStateWithLifecycle()
    val isLoading by viewModel.isQuizLoading.collectAsStateWithLifecycle()
    val currentIdx by viewModel.currentQuizIndex.collectAsStateWithLifecycle()
    val userAnswers by viewModel.quizAnswers.collectAsStateWithLifecycle()
    val quizCompleted by viewModel.quizCompleted.collectAsStateWithLifecycle()
    val quizSessions by viewModel.quizSessions.collectAsStateWithLifecycle()

    var selectedSubject by remember { mutableStateOf("Mathematics") }
    var selectedQuizType by remember { mutableStateOf("MCQ") }

    // Quiz Live countdown timer state
    var countdownSeconds by remember { mutableStateOf(120) }
    var isQuizRunning by remember { mutableStateOf(false) }

    // Start live countdown when quiz starts
    LaunchedEffect(isQuizRunning, countdownSeconds) {
        if (isQuizRunning && countdownSeconds > 0) {
            delay(1000)
            countdownSeconds--
            if (countdownSeconds == 0) {
                // Submit quiz instantly on timeout
                // Complete Quiz is handled inside ViewModel when next is clicked past limit
            }
        }
    }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Generating custom AI StudyGO Quiz...", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Text("Synthesizing questions, answer choices, and solver metrics", fontSize = 12.sp, color = Color.Gray)
            }
        }
    } else if (activeQuestions.isEmpty()) {
        // Selection Page & History Analytics
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Create Live AI Quiz or Mock Test", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Select Subject:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(subjects) { sub ->
                                val isSelected = selectedSubject == sub.name
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedSubject = sub.name },
                                    label = { Text(sub.name) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Quiz Format:", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        val types = listOf("MCQ", "True/False", "Short Answer")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            types.forEach { t ->
                                val isSelected = selectedQuizType == t
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedQuizType = t },
                                    label = { Text(t) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                viewModel.startQuizSession(selectedSubject, selectedQuizType)
                                countdownSeconds = 120
                                isQuizRunning = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PlayArrow, "Start")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Begin Timed Mock Test", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Subject-wise strengths and weaknesses tracking
            item {
                Text("Subject Strengths Analysis", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Math analysis
                        SubjectProgressRow("Mathematics", 85, Color(0xFF2196F3))
                        SubjectProgressRow("Biology", 78, Color(0xFF4CAF50))
                        SubjectProgressRow("Chemistry", 60, Color(0xFF9C27B0))
                        SubjectProgressRow("Physics", 42, Color(0xFFFF9800)) // Weakness!

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "💡 StudyGO Coach Recommendation:\nFocus on physics concepts and practice thermodynamics numerical solvers to lift your score trend.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // History Log
            item {
                Text("Historic Quizzes Taken", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (quizSessions.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("No test history found yet.", color = Color.Gray, fontSize = 13.sp)
                    }
                }
            } else {
                items(quizSessions) { session ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(session.subject, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(session.quizType, fontSize = 11.sp, color = Color.Gray)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${session.score} / ${session.totalQuestions}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (session.score.toFloat() / session.totalQuestions.toFloat() >= 0.7f) Color(0xFF4CAF50) else Color(0xFFFF9800)
                                )
                                Text("Score", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    } else {
        // Active Quiz Panel
        val activeQuestion = activeQuestions.getOrNull(currentIdx)
        if (activeQuestion != null && !quizCompleted) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header with Timer and progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Question ${currentIdx + 1} of ${activeQuestions.size}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Surface(
                        color = if (countdownSeconds <= 20) Color.Red.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "⏱️ ${countdownSeconds / 60}:${String.format("%02d", countdownSeconds % 60)}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            color = if (countdownSeconds <= 20) Color.Red else MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Progress Bar
                LinearProgressIndicator(
                    progress = { (currentIdx.toFloat() + 1) / activeQuestions.size.toFloat() },
                    modifier = Modifier.fillMaxWidth()
                )

                // Question Box
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                ) {
                    Text(
                        text = activeQuestion.question,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 22.sp,
                        modifier = Modifier.padding(20.dp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Options list (or text field for Short Answer)
                if (selectedQuizType == "Short Answer") {
                    var textInput by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = {
                            textInput = it
                            viewModel.answerQuizQuestion(currentIdx, it)
                        },
                        label = { Text("Your Answer Key") },
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        activeQuestion.options.forEach { option ->
                            val isSelected = userAnswers[currentIdx] == option
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.answerQuizQuestion(currentIdx, option) },
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray.copy(alpha = 0.5f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { viewModel.answerQuizQuestion(currentIdx, option) }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(option, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Navigation controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(
                        onClick = { viewModel.prevQuizQuestion() },
                        enabled = currentIdx > 0
                    ) {
                        Text("Previous")
                    }

                    Button(
                        onClick = { viewModel.nextQuizQuestion() },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(if (currentIdx == activeQuestions.size - 1) "Finish Quiz" else "Next Question")
                    }
                }
            }
        } else if (quizCompleted) {
            // Results Page
            isQuizRunning = false
            val sessionScore = quizSessions.firstOrNull()?.score ?: 0
            val sessionTotal = quizSessions.firstOrNull()?.totalQuestions ?: 5

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            if (sessionScore.toFloat() / sessionTotal.toFloat() >= 0.6f) Color(0xFF4CAF50).copy(alpha = 0.1f)
                            else Color(0xFFFF9800).copy(alpha = 0.1f),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (sessionScore.toFloat() / sessionTotal.toFloat() >= 0.6f) Icons.Default.CheckCircle else Icons.Default.Error,
                        contentDescription = "Done",
                        tint = if (sessionScore.toFloat() / sessionTotal.toFloat() >= 0.6f) Color(0xFF4CAF50) else Color(0xFFFF9800),
                        modifier = Modifier.size(54.dp)
                    )
                }

                Text("Timed Test Complete!", fontSize = 20.sp, fontWeight = FontWeight.Bold)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Your Mock Test Score", fontSize = 13.sp, color = Color.Gray)
                        Text(
                            text = "$sessionScore / $sessionTotal",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        Text("Accuracy: ${((sessionScore.toFloat() / sessionTotal.toFloat()) * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // Question Analysis list with answers
                Text("Instant Score Explanation:", fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Start))

                activeQuestions.forEachIndexed { i, q ->
                    val userAns = userAnswers[i] ?: "None"
                    val isCorrect = userAns.equals(q.correctAnswer, ignoreCase = true)

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Q${i+1}: ${q.question}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text("Your Answer: $userAns", color = if (isCorrect) Color(0xFF4CAF50) else Color.Red, fontSize = 12.sp)
                            if (!isCorrect) {
                                Text("Correct Answer: ${q.correctAnswer}", color = Color(0xFF4CAF50), fontSize = 12.sp)
                            }
                            Text(
                                "Explanation: StudyGO AI deconstructs this formula. The properties align with fundamental principles where the answer is ${q.correctAnswer}.",
                                fontSize = 11.sp,
                                color = Color.Gray,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            )
                        }
                    }
                }

                Button(
                    onClick = { viewModel.startQuizSession(selectedSubject, selectedQuizType) }, // restart quiz
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Retry Quiz Session")
                }

                OutlinedButton(
                    onClick = { viewModel.startQuizSession("Mathematics", "MCQ") ; viewModel.startQuizSession("", "") }, // reset back to select
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Return to Quiz Vault")
                }
            }
        }
    }
}

@Composable
fun SubjectProgressRow(subject: String, accuracy: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(subject, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Text("$accuracy% Accuracy", fontSize = 12.sp, color = color, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { accuracy.toFloat() / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = color,
            trackColor = color.copy(alpha = 0.1f)
        )
    }
}

// --- TAB 5: STUDY PLANNER & TIMER SCREEN ---
@Composable
fun StudyPlannerScreen(viewModel: StudyViewModel) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()

    val timerSeconds by viewModel.timerSeconds.collectAsStateWithLifecycle()
    val isTimerRunning by viewModel.isTimerRunning.collectAsStateWithLifecycle()
    val timerSubject by viewModel.selectedTimerSubject.collectAsStateWithLifecycle()

    var showAddTaskDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskSubject by remember { mutableStateOf("Mathematics") }
    var newTaskTime by remember { mutableStateOf("16:00") }

    var showTimerSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Exam Countdown Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Exam Countdown Goals", fontSize = 13.sp, color = Color.Gray)
                        Text("JEE Mains 2027", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "245 Days Left",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Live Study session timer shortcut
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("StudyGO Session Stopwatch", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Choose a subject, start our live count up, complete your revisions and write notes. This instantly logs study statistics.", fontSize = 11.sp, color = Color.Gray)

                    Spacer(modifier = Modifier.height(12.dp))

                    if (isTimerRunning || timerSeconds > 0) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Active: ${timerSubject.ifEmpty { "General Study" }}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                val hr = timerSeconds / 3600
                                val min = (timerSeconds % 3600) / 60
                                val sec = timerSeconds % 60
                                Text(
                                    text = String.format("%02d:%02d:%02d", hr, min, sec),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Row {
                                if (isTimerRunning) {
                                    IconButton(onClick = { viewModel.pauseTimer() }) { Icon(Icons.Default.Pause, "Pause") }
                                } else {
                                    IconButton(onClick = { viewModel.startTimer(timerSubject) }) { Icon(Icons.Default.PlayArrow, "Resume") }
                                }
                                IconButton(onClick = { viewModel.stopAndSaveTimer() }) { Icon(Icons.Default.Check, "Save", tint = Color(0xFF4CAF50)) }
                                IconButton(onClick = { viewModel.discardTimer() }) { Icon(Icons.Default.Delete, "Discard", tint = Color.Red) }
                            }
                        }
                    } else {
                        var quickSub by remember { mutableStateOf("Mathematics") }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val subsList = listOf("Mathematics", "Physics", "Chemistry", "Biology", "English")
                            Box(modifier = Modifier.weight(1f)) {
                                var expandedSub by remember { mutableStateOf(false) }
                                TextButton(onClick = { expandedSub = true }) {
                                    Text("Subject: $quickSub ▼", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                }
                                DropdownMenu(expanded = expandedSub, onDismissRequest = { expandedSub = false }) {
                                    subsList.forEach { sub ->
                                        DropdownMenuItem(text = { Text(sub) }, onClick = { quickSub = sub ; expandedSub = false })
                                    }
                                }
                            }

                            Button(
                                onClick = { viewModel.startTimer(quickSub) },
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Timer, "Start")
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Session")
                            }
                        }
                    }
                }
            }
        }

        // Daily Study Planner checklist
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Study Planner / Countdown Tasks", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { showAddTaskDialog = true }) {
                    Icon(Icons.Default.AddTask, "Add Task", tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        if (tasks.isEmpty()) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    Text("Zero planner events.", color = Color.Gray)
                }
            }
        } else {
            items(tasks) { task ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = task.isCompleted,
                            onCheckedChange = { viewModel.toggleTaskCompletion(task) }
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                task.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (task.isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurface
                            )
                            Text("Subject: ${task.subjectName} | Time: ${task.time} | Date: ${task.date}", fontSize = 11.sp, color = Color.Gray)
                        }

                        IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                            Icon(Icons.Default.Delete, "Delete", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Habits / Streaks
        item {
            Text("Habit & Motivation Trackers", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
        }

        items(habits) { habit ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (habit.isCompletedToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Check",
                            tint = if (habit.isCompletedToday) Color(0xFF4CAF50) else Color.Gray,
                            modifier = Modifier
                                .size(24.dp)
                                .clickable { viewModel.toggleHabitToday(habit) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = habit.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (habit.isCompletedToday) Color.Gray else MaterialTheme.colorScheme.onSurface
                            )
                            Text("Streak: ${habit.streak} Days 🔥", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    IconButton(onClick = { viewModel.deleteHabit(habit.id) }) {
                        Icon(Icons.Default.Delete, "Delete", tint = Color.Red.copy(alpha = 0.5f), modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Create Study Task / Planner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Task Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = newTaskTime,
                        onValueChange = { newTaskTime = it },
                        label = { Text("Time (e.g. 15:30)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Subject Dropdown mock selection
                    Text("Assign Subject:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    val sampleSubs = listOf("Mathematics", "Physics", "Chemistry", "Biology", "English")
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        sampleSubs.forEach { s ->
                            val isSel = s == newTaskSubject
                            FilterChip(
                                selected = isSel,
                                onClick = { newTaskSubject = s },
                                label = { Text(s) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newTaskTitle.isNotEmpty()) {
                            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                            viewModel.addTask(newTaskTitle, newTaskSubject, today, newTaskTime)
                            showAddTaskDialog = false
                            newTaskTitle = ""
                        }
                    }
                ) {
                    Text("Add Planner")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) { Text("Cancel") }
            }
        )
    }
}

// --- TAB 6: PROGRESS ANALYTICS SCREEN (CHARTS & BADGES) ---
@Composable
fun StatsScreen(viewModel: StudyViewModel) {
    val studySessions by viewModel.studySessions.collectAsStateWithLifecycle()
    val quizSessions by viewModel.quizSessions.collectAsStateWithLifecycle()
    val habits by viewModel.habits.collectAsStateWithLifecycle()
    val notes by viewModel.notes.collectAsStateWithLifecycle()

    val totalHours = studySessions.sumOf { it.durationMinutes } / 60
    val averageScore = if (quizSessions.isNotEmpty()) {
        (quizSessions.sumOf { it.score }.toFloat() / quizSessions.sumOf { it.totalQuestions }.toFloat()) * 100
    } else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High Level Metrics Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Total Study Hours", fontSize = 11.sp, color = Color.Gray)
                        Text("$totalHours hrs", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }

                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Avg Quiz Accuracy", fontSize = 11.sp, color = Color.Gray)
                        Text("${averageScore.toInt()}%", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                    }
                }
            }
        }

        // Custom drawn Weekly Study Hours Bar Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Weekly Study Log (Minutes)", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Draw custom graph
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    ) {
                        // Mock daily minutes for drawing: Mon, Tue, Wed, Thu, Fri, Sat, Sun
                        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        val minutes = listOf(120, 90, 60, 150, 80, 100, 40)
                        val maxMin = 180f

                        val widthPerBar = size.width / 7
                        val maxBarHeight = size.height - 40f

                        // Grid lines
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, size.height - 30f),
                            end = Offset(size.width, size.height - 30f)
                        )
                        drawLine(
                            color = Color.LightGray.copy(alpha = 0.3f),
                            start = Offset(0f, (size.height - 30f) / 2),
                            end = Offset(size.width, (size.height - 30f) / 2)
                        )

                        minutes.forEachIndexed { i, mins ->
                            val barHeight = (mins.toFloat() / maxMin) * maxBarHeight
                            val left = i * widthPerBar + (widthPerBar * 0.15f)
                            val top = size.height - 30f - barHeight
                            val barWidth = widthPerBar * 0.7f

                            // Draw Rounded Bar
                            drawRect(
                                color = if (i == 3) Color(0xFF0D47A1) else Color(0xFF1976D2).copy(alpha = 0.6f),
                                size = Size(barWidth, barHeight),
                                topLeft = Offset(left, top)
                            )
                        }
                    }

                    // Days label row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                        days.forEach { d ->
                            Text(d, fontSize = 11.sp, color = Color.Gray, modifier = Modifier.width(44.dp), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }

        // Custom drawn Subject Accuracy Pie Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Subject Study Time Distribution",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.Start)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Canvas(
                        modifier = Modifier.size(130.dp)
                    ) {
                        // Math: 35%, Physics: 25%, Chemistry: 20%, Biology: 20%
                        val angles = listOf(126f, 90f, 72f, 72f)
                        val colors = listOf(Color(0xFF2196F3), Color(0xFFFFC107), Color(0xFF9C27B0), Color(0xFF4CAF50))

                        var startAngle = 0f
                        angles.forEachIndexed { idx, angle ->
                            drawArc(
                                color = colors[idx],
                                startAngle = startAngle,
                                sweepAngle = angle,
                                useCenter = true,
                                size = Size(size.width, size.height)
                            )
                            startAngle += angle
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Legends Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendItem("Math", Color(0xFF2196F3))
                        LegendItem("Physics", Color(0xFFFFC107))
                        LegendItem("Chemistry", Color(0xFF9C27B0))
                        LegendItem("Biology", Color(0xFF4CAF50))
                    }
                }
            }
        }

        // Achievements and badges
        item {
            Text("StudyGO Unlockable Badges", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
        }

        item {
            val totalHabitStreak = habits.maxOfOrNull { it.streak } ?: 0
            val totalNotesCount = notes.size

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                BadgeCard("Streak Pioneer", "Complete habit streaks for 3 days", "🔥", totalHabitStreak >= 3)
                BadgeCard("Timer Master", "Perform at least 3 timed study sessions", "⏱️", studySessions.size >= 3)
                BadgeCard("Deep Learner", "Vault and summarize at least 2 long notes chapters", "🎓", totalNotesCount >= 2)
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).background(color, CircleShape))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
    }
}

@Composable
fun BadgeCard(title: String, desc: String, emoji: String, isUnlocked: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        ),
        border = if (isUnlocked) BorderStroke(1.dp, Color(0xFFFFB300).copy(alpha = 0.4f)) else null
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isUnlocked) Color(0xFFFFB300).copy(alpha = 0.15f) else Color.LightGray.copy(alpha = 0.2f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 20.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else Color.Gray
                )
                Text(desc, fontSize = 11.sp, color = Color.Gray)
            }

            if (isUnlocked) {
                Surface(
                    color = Color(0xFF4CAF50).copy(alpha = 0.15f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "UNLOCKED",
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            } else {
                Surface(
                    color = Color.LightGray.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(4.dp)
                ) {
                    Text(
                        "LOCKED",
                        color = Color.Gray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

// --- PROFILE SETTINGS DIALOG (CLASS, BOARD, GOALS) ---
@Composable
fun ProfileDialog(viewModel: StudyViewModel, onDismiss: () -> Unit) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()

    var className by remember { mutableStateOf(userProfile?.className ?: "Grade 12") }
    var board by remember { mutableStateOf(userProfile?.board ?: "CBSE") }
    var stream by remember { mutableStateOf(userProfile?.stream ?: "Science") }
    var examGoal by remember { mutableStateOf(userProfile?.examGoal ?: "JEE Mains 2027") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Study Profile Goals") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("StudyGO AI customizes chatbot advice, planners, quiz levels, and revision summaries based on your syllabus details below.", fontSize = 11.sp, color = Color.Gray)

                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Grade / Class") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = board,
                    onValueChange = { board = it },
                    label = { Text("Education Board / Univ") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = stream,
                    onValueChange = { stream = it },
                    label = { Text("Academic Stream") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = examGoal,
                    onValueChange = { examGoal = it },
                    label = { Text("Primary Exam Goal") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.updateProfile(className, board, stream, examGoal)
                    onDismiss()
                }
            ) {
                Text("Save Goals")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// --- ADMIN PANEL CONTROL DIALOG ---
@Composable
fun AdminPanelDialog(viewModel: StudyViewModel, onDismiss: () -> Unit) {
    val adminUsers by viewModel.adminUsers.collectAsStateWithLifecycle()
    val adminAnnouncements by viewModel.adminAnnouncements.collectAsStateWithLifecycle()

    var announcementInput by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("StudyGO AI Admin Console") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // System Metrics
                Text("System Health Metrics:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.04f))) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Mock Users", fontSize = 10.sp, color = Color.Gray)
                            Text("1,240", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Premium Subs", fontSize = 10.sp, color = Color.Gray)
                            Text("18%", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFFFB300))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("AI Calls Today", fontSize = 10.sp, color = Color.Gray)
                            Text("9,842", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                    }
                }

                // Users Management list
                Text("Manage Users (${adminUsers.size}):", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    adminUsers.forEach { user ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(user.email, fontSize = 10.sp, color = Color.Gray)
                                    if (user.reportedContentCount > 0) {
                                        Text("⚠️ Reported ${user.reportedContentCount} times", color = Color.Red, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row {
                                    IconButton(
                                        onClick = { viewModel.toggleUserPremiumStatus(user.id) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Star,
                                            contentDescription = "Prem Toggle",
                                            tint = if (user.isPremium) Color(0xFFFFB300) else Color.LightGray
                                        )
                                    }

                                    if (user.reportedContentCount > 0) {
                                        IconButton(onClick = { viewModel.moderateUserContent(user.id) }) {
                                            Icon(Icons.Default.Gavel, "Moderate", tint = Color.Red, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Push Announcements
                Text("Broadcast System Announcement:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                OutlinedTextField(
                    value = announcementInput,
                    onValueChange = { announcementInput = it },
                    placeholder = { Text("Type global study news/announcement...") },
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        if (announcementInput.isNotEmpty()) {
                            viewModel.addAdminAnnouncement(announcementInput)
                            announcementInput = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Publish Banner")
                }

                // Active Announcement List
                Text("Active announcements:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                adminAnnouncements.forEachIndexed { idx, announce ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.5.dp, Color.LightGray.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(announce, fontSize = 11.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.deleteAdminAnnouncement(idx) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = Color.Red, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Done") }
        }
    )
}

// --- PREMIUM UPGRADE DIALOG ---
@Composable
fun PremiumDialog(viewModel: StudyViewModel, onDismiss: () -> Unit) {
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    var purchaseSuccess by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.WorkspacePremium, "Premium", tint = Color(0xFFFFB300), modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("StudyGO Premium Max")
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (purchaseSuccess || userProfile?.isPremium == true) {
                    Text("🎉 Thank you! Premium Max has been successfully activated on your study profile. You now have unlimited access to all AI study tools.", fontWeight = FontWeight.Bold, color = Color(0xFF4CAF50))
                } else {
                    Text("Upgrade to StudyGO AI Premium Max to unlock full educational automation. Boost your grade trend starting today!", fontSize = 12.sp)

                    Divider()

                    PremiumFeatureBullet("Unlimited AI Coach chat loops", "No throttles on any study queries.")
                    PremiumFeatureBullet("Unlimited automated Quizzes & timed Tests", "Practice exams as many times as needed.")
                    PremiumFeatureBullet("Advanced detailed visual Analytics", "Detailed graphs of performance.")
                    PremiumFeatureBullet("Personalized daily AI study plans", "Syllabus tracking dynamically optimized.")
                    PremiumFeatureBullet("Offline notes support & backups", "Sync automatically with cloud caches.")

                    Divider()

                    Text(
                        text = "Price: $4.99 / Month (Mock Integration)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            if (userProfile?.isPremium == false && !purchaseSuccess) {
                Button(
                    onClick = {
                        viewModel.upgradeToPremium()
                        purchaseSuccess = true
                    }
                ) {
                    Text("Buy StudyGO Premium")
                }
            } else {
                Button(onClick = onDismiss) { Text("Awesome") }
            }
        },
        dismissButton = {
            if (userProfile?.isPremium == false && !purchaseSuccess) {
                TextButton(onClick = onDismiss) { Text("Later") }
            }
        }
    )
}

@Composable
fun PremiumFeatureBullet(title: String, desc: String) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.Check, "Checked", tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(desc, fontSize = 10.sp, color = Color.Gray)
        }
    }
}
