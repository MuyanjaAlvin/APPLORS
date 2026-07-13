package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: CinemaViewModel,
    onNavigateToPlayer: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val approvedMovies by viewModel.approvedMovies.collectAsState()
    val query by viewModel.searchQuery.collectAsState()
    val searchGenre by viewModel.searchGenre.collectAsState()
    val searchYear by viewModel.searchYear.collectAsState()
    val searchCountry by viewModel.searchCountry.collectAsState()

    var showFilters by remember { mutableStateOf(false) }

    // Instant searching algorithm
    val filteredMovies = approvedMovies.filter { movie ->
        val matchQuery = query.isEmpty() || movie.title.contains(query, ignoreCase = true) || movie.description.contains(query, ignoreCase = true)
        val matchGenre = searchGenre == "All" || movie.genre.contains(searchGenre, ignoreCase = true)
        val matchYear = searchYear == "All" || movie.releaseYear == searchYear
        val matchCountry = searchCountry == "All" || movie.country.contains(searchCountry, ignoreCase = true)

        matchQuery && matchGenre && matchYear && matchCountry
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Search Bar with Voice Search Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.updateSearchQuery(it) },
                placeholder = { Text("Search title, actors, genres...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.White) },
                trailingIcon = {
                    IconButton(onClick = {
                        // Voice Search simulation
                        Toast.makeText(context, "Listening... Say something!", Toast.LENGTH_SHORT).show()
                        viewModel.updateSearchQuery("Frontier")
                    }) {
                        Icon(Icons.Filled.Mic, contentDescription = "Voice Search", tint = PrimaryRed)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryRed,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.1f),
                    focusedContainerColor = CharcoalSlate,
                    unfocusedContainerColor = CharcoalSlate,
                    focusedTextColor = TextLight,
                    unfocusedTextColor = TextLight
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("search_text_input")
            )
            Spacer(modifier = Modifier.width(8.dp))

            // Filters trigger
            IconButton(
                onClick = { showFilters = !showFilters },
                colors = IconButtonDefaults.iconButtonColors(containerColor = if (showFilters) PrimaryRed else Color.White.copy(alpha = 0.05f))
            ) {
                Icon(
                    imageVector = Icons.Filled.Mic, // Or custom symbol
                    contentDescription = "Filter Toggle",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // Expanded Filter Section
        AnimatedVisibility(visible = showFilters) {
            GlassmorphicCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text("FILTER SELECTION", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.height(10.dp))

                // Genre selection row
                Text("Genre", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                FilterRow(
                    selected = searchGenre,
                    items = listOf("All", "Sci-Fi", "Action", "Drama", "Thriller", "Romance", "Documentary", "Comedy", "Horror"),
                    onSelect = { viewModel.updateGenreFilter(it) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Year selection row
                Text("Release Year", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                FilterRow(
                    selected = searchYear,
                    items = listOf("All", "2026", "2025"),
                    onSelect = { viewModel.updateYearFilter(it) }
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Country selection row
                Text("Origin Country", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                FilterRow(
                    selected = searchCountry,
                    items = listOf("All", "USA", "Nigeria", "Swahili", "Botswana", "Japan", "Kenya"),
                    onSelect = { viewModel.updateCountryFilter(it) }
                )
            }
        }

        // Search Results Section
        Text(
            text = if (query.isEmpty() && searchGenre == "All" && searchYear == "All" && searchCountry == "All") "Top Movies & Series" else "Search Results (${filteredMovies.size})",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 14.dp)
        )

        if (filteredMovies.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Search, contentDescription = "Not Found", tint = TextMuted, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No Matching Movies Found", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Try resetting filters or adjusting query terms.", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        viewModel.updateSearchQuery("")
                        viewModel.updateGenreFilter("All")
                        viewModel.updateYearFilter("All")
                        viewModel.updateCountryFilter("All")
                    }, colors = ButtonDefaults.buttonColors(containerColor = PrimaryRed)) {
                        Text("Reset All Filters", color = Color.White)
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 100.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredMovies) { movie ->
                    GridMovieItem(movie = movie, onClick = { onNavigateToPlayer(movie) })
                }
            }
        }
    }
}

@Composable
fun FilterRow(
    selected: String,
    items: List<String>,
    onSelect: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        val scrollState = rememberScrollState()
        Row(
            modifier = Modifier
                .horizontalScroll(scrollState)
                .padding(bottom = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items.forEach { label ->
                val isSel = selected == label
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (isSel) PrimaryRed else Color.White.copy(alpha = 0.05f))
                        .clickable { onSelect(label) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun GridMovieItem(
    movie: Movie,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(13f / 19f)
                .clip(RoundedCornerShape(12.dp))
                .background(com.example.ui.components.getProceduralGradient(movie.imageUrl))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Search, contentDescription = "View", tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(32.dp))
            }

            if (movie.isPremium) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(PrimaryRed)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("PREMIUM", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(movie.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${movie.releaseYear} • ${movie.duration}", color = TextMuted, fontSize = 11.sp)
    }
}
