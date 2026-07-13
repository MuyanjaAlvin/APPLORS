package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.Movie
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel
import com.example.ui.viewmodel.UserType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainAppLayout()
            }
        }
    }
}

enum class NavigationTab {
    HOME, SEARCH, BILLING, CREATOR, ADMIN, SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppLayout() {
    val viewModel: CinemaViewModel = viewModel()
    val context = LocalContext.current

    // Navigation and screen management state
    var isAuthenticated by remember { mutableStateOf(false) }
    var currentTab by remember { mutableStateOf(NavigationTab.HOME) }
    var activeMovieForPlayer by remember { mutableStateOf<Movie?>(null) }

    val currentUserType by viewModel.currentUserType.collectAsState()

    // Ensure tabs are synchronized if user changes type
    LaunchedEffect(currentUserType) {
        if (currentUserType == UserType.GUEST && (currentTab == NavigationTab.CREATOR || currentTab == NavigationTab.ADMIN)) {
            currentTab = NavigationTab.HOME
        }
        if (currentUserType == UserType.SUBSCRIBER && (currentTab == NavigationTab.CREATOR || currentTab == NavigationTab.ADMIN)) {
            currentTab = NavigationTab.HOME
        }
        if (currentUserType == UserType.CREATOR && currentTab == NavigationTab.ADMIN) {
            currentTab = NavigationTab.HOME
        }
    }

    if (!isAuthenticated) {
        AuthScreen(
            viewModel = viewModel,
            onAuthSuccess = { isAuthenticated = true }
        )
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().background(ObsidianDark),
        topBar = {
            if (activeMovieForPlayer == null) {
                TopAppBar(
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(PrimaryRed),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "K",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "KACINEMA",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 1.sp
                            )
                        }
                    },
                    actions = {
                        // Profile quick status switcher at the top right header for convenient testing
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PrimaryRed.copy(alpha = 0.15f))
                                .border(1.dp, PrimaryRed.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                                .clickable {
                                    // Cycles through all testing user categories
                                    val nextRole = when (currentUserType) {
                                        UserType.GUEST -> UserType.SUBSCRIBER
                                        UserType.SUBSCRIBER -> UserType.CREATOR
                                        UserType.CREATOR -> UserType.ADMIN
                                        UserType.ADMIN -> UserType.GUEST
                                    }
                                    viewModel.switchUserType(nextRole)
                                    android.widget.Toast.makeText(context, "Quick Switched to $nextRole Profile", android.widget.Toast.LENGTH_SHORT).show()
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = currentUserType.name,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Logout button
                        IconButton(onClick = { isAuthenticated = false }) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Log Out", tint = Color.White.copy(alpha = 0.6f))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = ObsidianDark)
                )
            }
        },
        bottomBar = {
            if (activeMovieForPlayer == null) {
                // Beautiful translucent bottom navigation
                NavigationBar(
                    containerColor = CharcoalSlate,
                    tonalElevation = 0.dp,
                    modifier = Modifier
                        .testTag("main_bottom_nav")
                        .border(width = 0.5.dp, color = Color.White.copy(alpha = 0.05f))
                ) {
                    val tabsList = mutableListOf(
                        NavigationTab.HOME to ("Home" to Icons.Filled.Home),
                        NavigationTab.SEARCH to ("Search" to Icons.Filled.Search),
                        NavigationTab.BILLING to ("Premium" to Icons.Filled.Star),
                    )

                    if (currentUserType == UserType.CREATOR || currentUserType == UserType.ADMIN) {
                        tabsList.add(NavigationTab.CREATOR to ("Studio" to Icons.Filled.VideoCameraBack))
                    }

                    if (currentUserType == UserType.ADMIN) {
                        tabsList.add(NavigationTab.ADMIN to ("Admin" to Icons.Filled.AdminPanelSettings))
                    }

                    tabsList.add(NavigationTab.SETTINGS to ("Settings" to Icons.Filled.Settings))

                    tabsList.forEach { (tab, details) ->
                        val (label, icon) = details
                        val isSelected = currentTab == tab

                        NavigationBarItem(
                            selected = isSelected,
                            onClick = { currentTab = tab },
                            icon = { Icon(imageVector = icon, contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = PrimaryRed,
                                selectedTextColor = PrimaryRed,
                                unselectedIconColor = TextMuted,
                                unselectedTextColor = TextMuted,
                                indicatorColor = PrimaryRed.copy(alpha = 0.15f)
                            )
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Screen transition router
            Crossfade(targetState = (activeMovieForPlayer != null) to currentTab, label = "dashboard_router") { state ->
                val isPlayerActive = state.first
                val tab = state.second
                if (isPlayerActive && activeMovieForPlayer != null) {
                    MoviePlayerScreen(
                        viewModel = viewModel,
                        movie = activeMovieForPlayer!!,
                        onBack = { activeMovieForPlayer = null }
                    )
                } else {
                    when (tab) {
                        NavigationTab.HOME -> {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToPlayer = { m -> activeMovieForPlayer = m },
                                onNavigateToSubscription = { currentTab = NavigationTab.BILLING }
                            )
                        }

                        NavigationTab.SEARCH -> {
                            SearchScreen(
                                viewModel = viewModel,
                                onNavigateToPlayer = { m -> activeMovieForPlayer = m }
                            )
                        }

                        NavigationTab.BILLING -> {
                            SubscriptionScreen(viewModel = viewModel)
                        }

                        NavigationTab.CREATOR -> {
                            CreatorScreen(viewModel = viewModel)
                        }

                        NavigationTab.ADMIN -> {
                            AdminScreen(viewModel = viewModel)
                        }

                        NavigationTab.SETTINGS -> {
                            SettingsScreen(
                                viewModel = viewModel,
                                onPlayOfflineMovie = { m -> activeMovieForPlayer = m }
                            )
                        }
                    }
                }
            }
        }
    }
}
