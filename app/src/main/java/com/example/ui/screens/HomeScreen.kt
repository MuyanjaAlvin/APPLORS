package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GlowingGradientButton
import com.example.ui.components.getProceduralGradient
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel
import com.example.ui.viewmodel.UserType

@Composable
fun HomeScreen(
    viewModel: CinemaViewModel,
    onNavigateToPlayer: (Movie) -> Unit,
    onNavigateToSubscription: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allMovies by viewModel.allMovies.collectAsState()
    val approvedMovies by viewModel.approvedMovies.collectAsState()
    val userType by viewModel.currentUserType.collectAsState()
    val watchHistory by viewModel.watchHistory.collectAsState()
    val watchlistIds by viewModel.watchlistIds.collectAsState()

    val aiRecommendations by viewModel.aiRecommendations.collectAsState()
    val aiLoading by viewModel.aiLoading.collectAsState()
    val aiTrendingPrediction by viewModel.aiTrendingPredictionText.collectAsState()

    // Trigger AI Recommendations on load
    LaunchedEffect(Unit) {
        if (aiRecommendations.isEmpty()) {
            viewModel.generateAIRecommendations()
        }
    }

    val scrollState = rememberScrollState()

    // Filter categories
    val trendingMovies = approvedMovies.filter { it.category == "Trending" }
    val popularMovies = approvedMovies.filter { it.category == "Popular" }
    val recentlyAdded = approvedMovies.filter { it.category == "Recently Added" }
    val africanMovies = approvedMovies.filter { it.category == "African Movies" }
    val actionMovies = approvedMovies.filter { it.genre.contains("Action", ignoreCase = true) }
    val comedyMovies = approvedMovies.filter { it.genre.contains("Comedy", ignoreCase = true) }
    val seriesMovies = approvedMovies.filter { it.category == "Series" }

    // Hero movie selection (first item in Trending)
    val heroMovie = trendingMovies.firstOrNull() ?: approvedMovies.firstOrNull()

    var selectedCategoryFilter by remember { mutableStateOf("All Movies") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .verticalScroll(scrollState)
    ) {
        // --- 1. HERO BANNER (Floating Card Aspect Ratio) ---
        if (heroMovie != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp)
                    .aspectRatio(1.6f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(getProceduralGradient(heroMovie.imageUrl))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
            ) {
                // Shadow overlay for dark cinematic contrast
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.2f),
                                    Color.Transparent,
                                    Color(0xFF0A0A0A).copy(alpha = 0.9f)
                                )
                            )
                        )
                )

                // Hero Content Layout (Left-aligned like the Elegant Dark HTML)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(ElectricGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "TOP 10",
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "#1 in Movies Today",
                            color = Color(0xFFCBD5E1), // slate-300
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = heroMovie.title,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { onNavigateToPlayer(heroMovie) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("hero_play_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Play",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val isFav = watchlistIds.contains(heroMovie.id)
                        Button(
                            onClick = { viewModel.toggleWatchlist(heroMovie.id) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(44.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Filled.Check else Icons.Filled.Add,
                                contentDescription = "Watchlist",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- CATEGORIES (Horizontal Scroll Bar) ---
        val categories = listOf("All Movies", "Action", "Comedy", "African", "Series")
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                val isSelected = selectedCategoryFilter == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSelected) Color(0x1ADC2626) else Color.White.copy(alpha = 0.05f))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) Color(0x4DDC2626) else Color.White.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(20.dp)
                        )
                        .clickable { selectedCategoryFilter = category }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) PrimaryRed else TextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // --- 2. AI TRENDS TICKER ---
        if (selectedCategoryFilter == "All Movies") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = "AI",
                        tint = ElectricGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "KACINEMA AI PREDICTOR",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ElectricGold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = aiTrendingPrediction,
                            fontSize = 12.sp,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // --- 3. DYNAMIC CONTINUE WATCHING CAROUSEL ---
        if (watchHistory.isNotEmpty() && selectedCategoryFilter == "All Movies") {
            MovieSectionHeader(title = "Continue Watching")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(watchHistory) { item ->
                    val movie = allMovies.firstOrNull { it.id == item.movieId }
                    if (movie != null) {
                        ContinueWatchingCard(
                            movie = movie,
                            history = item,
                            onClick = { onNavigateToPlayer(movie) }
                        )
                    }
                }
            }
        }

        // --- 4. AI PERSONALIZED RECOMMENDATIONS (GEMINI) ---
        if (selectedCategoryFilter == "All Movies") {
            MovieSectionHeader(
                title = "AI Recommended For You",
                isAISuggested = true,
                onRefreshAI = { viewModel.generateAIRecommendations() }
            )
            if (aiLoading) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(3) {
                        Box(
                            modifier = Modifier
                                .size(130.dp, 190.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.05f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryRed, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            } else {
                val recommendationList = if (aiRecommendations.isNotEmpty()) aiRecommendations else approvedMovies.take(3)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommendationList) { movie ->
                        MovieCard(movie = movie, onClick = { onNavigateToPlayer(movie) })
                    }
                }
            }
        }

        // --- 5. SYSTEM CATEGORIES CAROUSELS (Filtered) ---
        if (selectedCategoryFilter == "All Movies" || selectedCategoryFilter == "Series") {
            MovieSectionList(title = "Trending", movies = trendingMovies, onClick = onNavigateToPlayer)
        }
        if (selectedCategoryFilter == "All Movies") {
            MovieSectionList(title = "Popular", movies = popularMovies, onClick = onNavigateToPlayer)
        }
        if (selectedCategoryFilter == "All Movies" || selectedCategoryFilter == "African") {
            MovieSectionList(title = "African Movies", movies = africanMovies, onClick = onNavigateToPlayer)
        }
        if (selectedCategoryFilter == "All Movies") {
            MovieSectionList(title = "Recently Added", movies = recentlyAdded, onClick = onNavigateToPlayer)
            MovieSectionList(title = "Hollywood Blockbusters", movies = approvedMovies.filter { it.country == "USA" }, onClick = onNavigateToPlayer)
        }
        if (selectedCategoryFilter == "All Movies" || selectedCategoryFilter == "Comedy") {
            MovieSectionList(title = "Comedy Night", movies = comedyMovies, onClick = onNavigateToPlayer)
        }
        if (selectedCategoryFilter == "All Movies" || selectedCategoryFilter == "Action") {
            MovieSectionList(title = "Action Packed", movies = actionMovies, onClick = onNavigateToPlayer)
        }
        if (selectedCategoryFilter == "All Movies" || selectedCategoryFilter == "Series") {
            MovieSectionList(title = "TV Series", movies = seriesMovies, onClick = onNavigateToPlayer)
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun MovieSectionHeader(
    title: String,
    isAISuggested: Boolean = false,
    onRefreshAI: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            if (isAISuggested) {
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(PrimaryRed.copy(alpha = 0.2f))
                        .border(1.dp, PrimaryRed, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("GEMINI AI", color = PrimaryRed, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (onRefreshAI != null) {
            Icon(
                imageVector = Icons.Filled.Refresh,
                contentDescription = "Refresh Recommendations",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onRefreshAI() }
            )
        } else {
            Text(
                text = "See All",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MovieSectionList(
    title: String,
    movies: List<Movie>,
    onClick: (Movie) -> Unit
) {
    if (movies.isNotEmpty()) {
        Column {
            MovieSectionHeader(title = title)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(movies) { movie ->
                    MovieCard(movie = movie, onClick = onClick)
                }
            }
        }
    }
}

@Composable
fun MovieCard(
    movie: Movie,
    onClick: (Movie) -> Unit
) {
    Column(
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick(movie) }
            .testTag("movie_card_${movie.id}")
    ) {
        Box(
            modifier = Modifier
                .size(130.dp, 190.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(getProceduralGradient(movie.imageUrl))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
        ) {
            // Draw stylized play icon on card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Play",
                    tint = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.size(36.dp)
                )
            }

            // Rating / Premium flags
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = "Rating", tint = ElectricGold, modifier = Modifier.size(10.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(movie.rating.toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }

                if (movie.isPremium) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PrimaryRed)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("PREMIUM", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = movie.title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = "${movie.releaseYear} • ${movie.duration}",
            color = TextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
fun ContinueWatchingCard(
    movie: Movie,
    history: com.example.data.model.WatchHistory,
    onClick: () -> Unit
) {
    val progressRatio = history.resumeTimeMs.toFloat() / history.totalDurationMs.toFloat()

    Column(
        modifier = Modifier
            .width(220.dp)
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(220.dp, 125.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(getProceduralGradient(movie.imageUrl))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayCircle,
                    contentDescription = "Resume",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(42.dp)
                )
            }

            // Progress bar at the bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Resume",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${(history.resumeTimeMs / 1000 / 60)} mins left",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 10.sp
                    )
                }
                LinearProgressIndicator(
                    progress = progressRatio.coerceIn(0f, 1f),
                    color = PrimaryRed,
                    trackColor = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = movie.title,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
