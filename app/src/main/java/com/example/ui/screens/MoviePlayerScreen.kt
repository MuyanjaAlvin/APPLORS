package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GlowingGradientButton
import com.example.ui.theme.*
import com.example.ui.components.getProceduralGradient
import com.example.ui.theme.PrimaryRed
import com.example.ui.viewmodel.CinemaViewModel
import com.example.ui.viewmodel.UserType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviePlayerScreen(
    viewModel: CinemaViewModel,
    movie: Movie,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // ViewModel state bindings
    val userType by viewModel.currentUserType.collectAsState()
    val progressMs by viewModel.playerProgressMs.collectAsState()
    val playbackSpeed by viewModel.playerPlaybackSpeed.collectAsState()
    val playerQuality by viewModel.playerQuality.collectAsState()
    val audioLanguage by viewModel.playerAudioLanguage.collectAsState()
    val subtitlesEnabled by viewModel.playerSubtitlesEnabled.collectAsState()
    val subtitleLanguage by viewModel.playerSubtitleLanguage.collectAsState()
    val isPiPMode by viewModel.isPiPMode.collectAsState()

    val watchlistIds by viewModel.watchlistIds.collectAsState()
    val favoriteIds by viewModel.favoriteIds.collectAsState()
    val reviews by viewModel.getReviewsForMovie(movie.id).collectAsState(initial = emptyList())

    // Local player controls
    var isPlaying by remember { mutableStateOf(true) }
    var showPlayerControls by remember { mutableStateOf(true) }
    var isFullscreen by remember { mutableStateOf(false) }

    // Simulation timing constants (assume 2h movie = 7200 seconds)
    val totalDurationMs = 120 * 60 * 1000L

    // Show Dialog to resume if there's history
    var showResumeDialog by remember { mutableStateOf(false) }
    var initialResumeChecked by remember { mutableStateOf(false) }

    // Settings panel toggles
    var showQualitySheet by remember { mutableStateOf(false) }
    var showAudioSheet by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }

    // Social states
    var userComment by remember { mutableStateOf("") }
    var userRating by remember { mutableStateOf(5) }

    // Trigger resume dialog check once on launch
    LaunchedEffect(movie.id) {
        viewModel.startPlayingMovie(movie)
        if (progressMs > 5000L && !initialResumeChecked) {
            showResumeDialog = true
            initialResumeChecked = true
        }
    }

    // Auto-hide player controls after 5 seconds of idle
    LaunchedEffect(showPlayerControls, isPlaying) {
        if (showPlayerControls && isPlaying) {
            delay(5000)
            showPlayerControls = false
        }
    }

    // Simulate player progress ticking
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(1000)
            val current = progressMs
            val step = (1000 * playbackSpeed).toLong()
            if (current + step < totalDurationMs) {
                viewModel.updatePlayerProgress(current + step)
            } else {
                viewModel.updatePlayerProgress(totalDurationMs)
                isPlaying = false
            }
        }
    }

    // Check if user has active subscription for premium content
    val isPremiumRestricted = movie.isPremium && (userType == UserType.GUEST)

    if (isPremiumRestricted) {
        PremiumRestrictionView(movie = movie, onBack = onBack, onSubscribe = {
            onBack()
            // Direct to subscription page
        })
        return
    }

    if (isPiPMode) {
        // Picture-in-Picture overlapping miniature layout
        MiniPiPPlayer(
            movie = movie,
            isPlaying = isPlaying,
            onTogglePlay = { isPlaying = !isPlaying },
            onClosePiP = { viewModel.setPiPMode(false) }
        )
        return
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        topBar = {
            if (showPlayerControls && !isFullscreen) {
                TopAppBar(
                    title = {
                        Column {
                            Text(movie.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            Text(movie.genre, fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f))
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            viewModel.stopPlayingMovie()
                            onBack()
                        }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    actions = {
                        IconButton(onClick = { showSubtitleSheet = true }) {
                            Icon(Icons.Outlined.Subtitles, contentDescription = "Subtitles", tint = Color.White)
                        }
                        IconButton(onClick = { showAudioSheet = true }) {
                            Icon(Icons.Filled.Hearing, contentDescription = "Audio Language", tint = Color.White)
                        }
                        IconButton(onClick = { showQualitySheet = true }) {
                            Icon(Icons.Filled.Settings, contentDescription = "Quality Settings", tint = Color.White)
                        }
                        IconButton(onClick = { viewModel.setPiPMode(true) }) {
                            Icon(Icons.Filled.PictureInPictureAlt, contentDescription = "PiP Mode", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black.copy(alpha = 0.6f))
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianDark)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            // --- PLAYER DRAWING CANVAS (Simulated active player) ---
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black)
                        .clickable { showPlayerControls = !showPlayerControls }
                        .testTag("player_canvas")
                ) {
                    // Movie Procedural background
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(getProceduralGradient(movie.imageUrl))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Draw spinning radar/rings simulating video stream play
                            if (isPlaying) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.05f),
                                    radius = (progressMs % 3000L) / 5f
                                )
                            }
                        }
                    }

                    // Subtitle Text Overlay
                    if (subtitlesEnabled) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = getSimulatedSubtitle(progressMs, subtitleLanguage),
                                color = ElectricGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    // --- Skip Intro and Credits Overlays ---
                    val seconds = progressMs / 1000
                    if (seconds in 10..30) {
                        // Skip Intro button
                        Button(
                            onClick = {
                                viewModel.updatePlayerProgress(35000L) // Skip to 35s
                                Toast.makeText(context, "Intro Skipped", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 48.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("Skip Intro ⏩", color = Color.White, fontSize = 11.sp)
                        }
                    }

                    if (seconds > 7000) {
                        // Skip Credits button
                        Button(
                            onClick = {
                                viewModel.updatePlayerProgress(totalDurationMs)
                                isPlaying = false
                                Toast.makeText(context, "Credits Skipped", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.8f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 16.dp, bottom = 48.dp)
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(4.dp)),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text("Skip Credits ⏩", color = Color.White, fontSize = 11.sp)
                        }
                    }

                    // --- HUD Controls Layer ---
                    AnimatedVisibility(
                        visible = showPlayerControls,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f))
                        ) {
                            // Large Center Play/Pause & seeking buttons
                            Row(
                                modifier = Modifier.align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(28.dp)
                            ) {
                                IconButton(onClick = {
                                    val newProg = maxOf(0L, progressMs - 10000L)
                                    viewModel.updatePlayerProgress(newProg)
                                }) {
                                    Icon(Icons.Filled.Replay10, contentDescription = "Rewind 10s", tint = Color.White, modifier = Modifier.size(36.dp))
                                }

                                IconButton(onClick = { isPlaying = !isPlaying }) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.PauseCircleFilled else Icons.Filled.PlayCircleFilled,
                                        contentDescription = "Play/Pause",
                                        tint = Color.White,
                                        modifier = Modifier.size(64.dp)
                                    )
                                }

                                IconButton(onClick = {
                                    val newProg = minOf(totalDurationMs, progressMs + 10000L)
                                    viewModel.updatePlayerProgress(newProg)
                                }) {
                                    Icon(Icons.Filled.Forward10, contentDescription = "Forward 10s", tint = Color.White, modifier = Modifier.size(36.dp))
                                }
                            }

                            // Progress controller slider at bottom
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                val currentMin = (progressMs / 1000) / 60
                                val currentSec = (progressMs / 1000) % 60
                                val totalMin = (totalDurationMs / 1000) / 60

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = String.format("%02d:%02d", currentMin, currentSec),
                                        color = Color.White,
                                        fontSize = 11.sp
                                    )
                                    Text(
                                        text = String.format("%02d:00", totalMin),
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 11.sp
                                    )
                                }

                                Slider(
                                    value = progressMs.toFloat(),
                                    onValueChange = { viewModel.updatePlayerProgress(it.toLong()) },
                                    valueRange = 0f..totalDurationMs.toFloat(),
                                    colors = SliderDefaults.colors(
                                        thumbColor = PrimaryRed,
                                        activeTrackColor = PrimaryRed,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.24f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            // Speed indicator top corner
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(top = 70.dp, start = 16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.15f))
                                    .clickable {
                                        val speeds = listOf(0.5f, 1.0f, 1.25f, 1.5f, 2.0f)
                                        val nextIdx = (speeds.indexOf(playbackSpeed) + 1) % speeds.size
                                        viewModel.updatePlaybackSpeed(speeds[nextIdx])
                                        Toast
                                            .makeText(context, "Speed: ${speeds[nextIdx]}x", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("Speed: ${playbackSpeed}x", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            // Subtitle overlay indicator top right
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 70.dp, end = 16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (subtitlesEnabled) PrimaryRed else Color.White.copy(alpha = 0.15f))
                                    .clickable { viewModel.toggleSubtitles(!subtitlesEnabled) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text("CC", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // --- MOVIE DETAIL ACTIONS ---
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = movie.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row(
                        modifier = Modifier.padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = "Rating", tint = ElectricGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${movie.rating} • ${movie.releaseYear} • ${movie.duration} • ${movie.country}",
                            color = TextMuted,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(movie.ageRating, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Text(
                        text = movie.description,
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Action buttons bar (Favorites, Watchlist, Download)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        val isFav = favoriteIds.contains(movie.id)
                        val isWatch = watchlistIds.contains(movie.id)

                        MovieActionButton(
                            icon = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            label = if (isFav) "Favorited" else "Favorite",
                            activeTint = PrimaryRed,
                            isActive = isFav,
                            onClick = { viewModel.toggleFavorite(movie.id) }
                        )

                        MovieActionButton(
                            icon = if (isWatch) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            label = if (isWatch) "In Watchlist" else "Watchlist",
                            activeTint = MaterialTheme.colorScheme.secondary,
                            isActive = isWatch,
                            onClick = { viewModel.toggleWatchlist(movie.id) }
                        )

                        MovieActionButton(
                            icon = Icons.Filled.Download,
                            label = "Download",
                            activeTint = LaserCyan,
                            isActive = false,
                            onClick = {
                                viewModel.downloadMovie(movie)
                                Toast.makeText(context, "Download started successfully offline!", Toast.LENGTH_LONG).show()
                            }
                        )

                        MovieActionButton(
                            icon = Icons.Outlined.Share,
                            label = "Share",
                            onClick = {
                                Toast.makeText(context, "Share link copied! Send to friends.", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }

                    Divider(color = BorderColor, modifier = Modifier.padding(vertical = 16.dp))

                    // Reviews Section Header
                    Text(
                        text = "Viewer Reviews (${reviews.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Write Review Input Row
                    GlassmorphicCard(modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Rate:", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Row {
                                (1..5).forEach { stars ->
                                    val icon = if (stars <= userRating) Icons.Filled.Star else Icons.Outlined.Star
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = "$stars Stars",
                                        tint = ElectricGold,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clickable { userRating = stars }
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = userComment,
                                onValueChange = { userComment = it },
                                placeholder = { Text("Share your thoughts about the movie...", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryRed,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f)
                                ),
                                modifier = Modifier.weight(1f).testTag("comment_input_field")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = {
                                    if (userComment.isNotEmpty()) {
                                        viewModel.addMovieReview(movie.id, userComment, userRating.toFloat())
                                        userComment = ""
                                        Toast.makeText(context, "Review added!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier
                                    .background(PrimaryRed, CircleShape)
                                    .size(44.dp)
                                    .testTag("submit_review_btn")
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = "Send", tint = Color.White)
                            }
                        }
                    }
                }
            }

            // Reviews list items
            items(reviews) { r ->
                ReviewItem(review = r)
            }

            item {
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        // --- Bottom Sheets Simulation ---
        if (showQualitySheet) {
            QualitySelectionDialog(
                current = playerQuality,
                onSelect = {
                    viewModel.updatePlayerQuality(it)
                    showQualitySheet = false
                },
                onDismiss = { showQualitySheet = false }
            )
        }

        if (showAudioSheet) {
            AudioSelectionDialog(
                current = audioLanguage,
                onSelect = {
                    viewModel.updateAudioLanguage(it)
                    showAudioSheet = false
                },
                onDismiss = { showAudioSheet = false }
            )
        }

        if (showSubtitleSheet) {
            SubtitleSelectionDialog(
                currentEnabled = subtitlesEnabled,
                currentLang = subtitleLanguage,
                onToggle = { viewModel.toggleSubtitles(it) },
                onSelectLang = {
                    viewModel.updateSubtitleLanguage(it)
                    showSubtitleSheet = false
                },
                onDismiss = { showSubtitleSheet = false }
            )
        }

        // Resume Playback Prompt Dialog
        if (showResumeDialog) {
            AlertDialog(
                onDismissRequest = { showResumeDialog = false },
                title = { Text("Resume Playback?", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    val savedMins = (progressMs / 1000) / 60
                    Text("We saved your progress from last time. Would you like to resume watching from minute $savedMins?", color = Color.White.copy(alpha = 0.8f))
                },
                confirmButton = {
                    Button(onClick = { showResumeDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)) {
                        Text("Resume Playback", color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.updatePlayerProgress(0L)
                        showResumeDialog = false
                    }) {
                        Text("Restart From Beginning", color = Color.White.copy(alpha = 0.6f))
                    }
                },
                containerColor = CharcoalSlate
            )
        }
    }
}

@Composable
fun MovieActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    activeTint: Color = Color.White,
    isActive: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) activeTint else Color.White.copy(alpha = 0.6f),
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isActive) Color.White else TextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun ReviewItem(review: com.example.data.model.MovieReview) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .background(Color.White.copy(alpha = 0.02f), RoundedCornerShape(8.dp))
            .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(PrimaryRed.copy(alpha = 0.2f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = review.userName.take(1),
                        color = PrimaryRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = review.userName,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row {
                (1..5).forEach { index ->
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Star",
                        tint = if (index <= review.rating) ElectricGold else Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = review.comment,
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 12.sp
        )
    }
}

// Dialog selectors
@Composable
fun QualitySelectionDialog(
    current: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Streaming Quality", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                listOf("Auto (Adaptive)", "1080p (FHD)", "720p (HD)", "480p (SD)").forEach { q ->
                    val value = q.substringBefore(" ")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(value) }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(q, color = Color.White)
                        if (current == value) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = PrimaryRed)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = CharcoalSlate
    )
}

@Composable
fun AudioSelectionDialog(
    current: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Audio Language", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                listOf("Original (English)", "Yoruba", "Swahili", "French (Doubled)", "Spanish (Latin)").forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(lang) }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(lang, color = Color.White)
                        if (current == lang) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = PrimaryRed)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = CharcoalSlate
    )
}

@Composable
fun SubtitleSelectionDialog(
    currentEnabled: Boolean,
    currentLang: String,
    onToggle: (Boolean) -> Unit,
    onSelectLang: (String) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Subtitles Preferences", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable Subtitles", color = Color.White)
                    Switch(
                        checked = currentEnabled,
                        onCheckedChange = onToggle,
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryRed, checkedTrackColor = PrimaryRed.copy(alpha = 0.5f))
                    )
                }

                Divider(color = BorderColor)

                listOf("English [CC]", "Yoruba", "Swahili", "Spanish", "Arabic").forEach { lang ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = currentEnabled) { onSelectLang(lang) }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(lang, color = if (currentEnabled) Color.White else Color.White.copy(alpha = 0.3f))
                        if (currentLang == lang && currentEnabled) {
                            Icon(Icons.Filled.Check, contentDescription = "Selected", tint = PrimaryRed)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = CharcoalSlate
    )
}

@Composable
fun MiniPiPPlayer(
    movie: Movie,
    isPlaying: Boolean,
    onTogglePlay: () -> Unit,
    onClosePiP: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(CharcoalSlate, RoundedCornerShape(12.dp))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp, 60.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(getProceduralGradient(movie.imageUrl))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(movie.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                Text(movie.genre, fontSize = 10.sp, color = TextMuted)
            }
            Row {
                IconButton(onClick = onTogglePlay) {
                    Icon(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White)
                }
                IconButton(onClick = onClosePiP) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun PremiumRestrictionView(
    movie: Movie,
    onBack: () -> Unit,
    onSubscribe: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F13))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().maxWidthIn(maxWidth = 400.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Lock,
                contentDescription = "Locked",
                tint = PrimaryRed,
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Premium Content Only",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "'${movie.title}' requires an active KACINEMA Subscriber subscription. Guests are restricted from premium streams.",
                color = TextMuted,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            GlowingGradientButton(
                text = "View Subscription Plans",
                onClick = onSubscribe,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = onBack) {
                Text("Back to Home", color = Color.White)
            }
        }
    }
}

// Procedural Subtitle Generator
fun getSimulatedSubtitle(progressMs: Long, language: String): String {
    val seconds = progressMs / 1000
    return when (language) {
        "Yoruba" -> {
            when {
                seconds in 0..10 -> "KACINEMA gbe ere nla yi wa fun yin..."
                seconds in 11..25 -> "Inú mi dùn láti rí gbogbo yín lẹ́ẹ̀kan sí i."
                seconds in 26..40 -> "A gbọ́dọ̀ tọ́jú àṣírí yìí rí kí a tó rí iṣẹ́ nla wa ṣe."
                else -> "KACINEMA - Jẹ́ kí a máa wòó papọ̀."
            }
        }
        "Swahili" -> {
            when {
                seconds in 0..10 -> "KACINEMA inakuletea filamu hii ya kusisimua..."
                seconds in 11..25 -> "Nimefurahi sana kuwaona tena hapa leo."
                seconds in 26..40 -> "Lazima tulinde siri hii kwa gharama yoyote."
                else -> "Asante kwa kuendelea kutazama KACINEMA."
            }
        }
        else -> {
            // English default
            when {
                seconds in 0..10 -> "[Cinematic intro music playing softly...]"
                seconds in 11..25 -> "I am incredibly honored to welcome you all back."
                seconds in 26..40 -> "We must protect this prototype warp drive at all costs!"
                else -> "The signals are converging... we are out of time!"
            }
        }
    }
}
