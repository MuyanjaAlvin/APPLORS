package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CreatorMetrics
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GlowingGradientButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorScreen(
    viewModel: CinemaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val metrics by viewModel.getCreatorMetrics("KACINEMA Studios").collectAsState(initial = CreatorMetrics("KACINEMA Studios", 2894000L, 195000, 754320.00))

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var genre by remember { mutableStateOf("Action") }
    var duration by remember { mutableStateOf("1h 50m") }
    var releaseYear by remember { mutableStateOf("2026") }
    var ageRating by remember { mutableStateOf("PG-13") }
    var language by remember { mutableStateOf("English") }
    var country by remember { mutableStateOf("Nigeria") }
    var isPremium by remember { mutableStateOf(true) }
    var thumbnailSeed by remember { mutableStateOf("g2") } // styling code

    var isUploading by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Creator Analytics Studio",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Track your streaming metrics, view sub-counts, check accumulated earnings, and upload cinema titles directly.",
            fontSize = 13.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        // --- METRICS ROW ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricCard(
                label = "Total Views",
                value = formatMetric(metrics?.totalViews ?: 0L),
                icon = Icons.Filled.PlayArrow,
                color = PrimaryRed,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Subscribers",
                value = formatMetric(metrics?.totalSubscribers?.toLong() ?: 0L),
                icon = Icons.Filled.People,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Earnings",
                value = String.format("$%.2f", metrics?.totalEarnings ?: 0.0),
                icon = Icons.Filled.AttachMoney,
                color = LaserCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // --- ANALYTICAL CHART ---
        Text("Weekly View Growth (Millions)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.02f))
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val gridLines = 4
                val spacingY = size.height / gridLines
                for (i in 0..gridLines) {
                    val y = i * spacingY
                    drawLine(
                        color = Color.White.copy(alpha = 0.05f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 2f
                    )
                }

                // Bar charts simulation drawing view statistics
                val viewsList = listOf(1.2f, 1.8f, 1.5f, 2.4f, 2.1f, 2.9f, 3.4f)
                val barSpacing = size.width / (viewsList.size)
                val maxVal = 4f

                viewsList.forEachIndexed { idx, value ->
                    val x = idx * barSpacing + (barSpacing * 0.15f)
                    val barWidth = barSpacing * 0.7f
                    val barHeight = (value / maxVal) * size.height
                    val y = size.height - barHeight

                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(PrimaryRed, Color(0xFF530306))
                        ),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach {
                Text(it, color = TextMuted, fontSize = 11.sp, textAlign = TextAlign.Center)
            }
        }

        // --- MOVIE UPLOAD FORM ---
        Text("Upload New Cinema Title", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Movie Title") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("upload_title_field")
            )

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Long Description") },
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).testTag("upload_desc_field")
            )

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                // Genre selector simulation
                OutlinedTextField(
                    value = genre,
                    onValueChange = { genre = it },
                    label = { Text("Genre") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )

                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Duration") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                OutlinedTextField(
                    value = releaseYear,
                    onValueChange = { releaseYear = it },
                    label = { Text("Release Year") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )

                OutlinedTextField(
                    value = ageRating,
                    onValueChange = { ageRating = it },
                    label = { Text("Age Rating") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                    modifier = Modifier.weight(1f)
                )
            }

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                OutlinedTextField(
                    value = language,
                    onValueChange = { language = it },
                    label = { Text("Language") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )

                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text("Origin Country") },
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                    modifier = Modifier.weight(1f)
                )
            }

            // Thumbnail selection simulation
            Text("Select Procedural Poster Cover Art", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val coverArtList = listOf(
                    "g1" to "Navy", "g2" to "Crimson", "g3" to "Romance", "g4" to "Sunset", "g5" to "Emerald"
                )
                coverArtList.forEach { (code, label) ->
                    val isSel = thumbnailSeed == code
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSel) PrimaryRed else Color.White.copy(alpha = 0.05f))
                            .border(1.dp, if (isSel) PrimaryRed else Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                            .clickable { thumbnailSeed = code }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 11.sp)
                    }
                }
            }

            // Premium Toggler
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Premium Access Required", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Only active subscribers can stream this movie.", color = TextMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = isPremium,
                    onCheckedChange = { isPremium = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryRed, checkedTrackColor = PrimaryRed.copy(alpha = 0.5f))
                )
            }

            if (isUploading) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryRed)
                }
            } else {
                GlowingGradientButton(
                    text = "Submit Movie For Moderation",
                    onClick = {
                        if (title.isEmpty() || description.isEmpty()) {
                            Toast.makeText(context, "Please enter Title and Description", Toast.LENGTH_SHORT).show()
                        } else {
                            isUploading = true
                            viewModel.uploadNewMovie(
                                title = title,
                                description = description,
                                genre = genre,
                                duration = duration,
                                releaseYear = releaseYear,
                                ageRating = ageRating,
                                language = language,
                                country = country,
                                isPremium = isPremium,
                                thumbnailSeed = thumbnailSeed
                            )

                            // Fake upload delay
                            kotlin.concurrent.thread {
                                Thread.sleep(2000)
                                isUploading = false
                                title = ""
                                description = ""
                                kotlin.concurrent.thread {
                                    // Main thread toast
                                    android.os.Looper.prepare()
                                    Toast.makeText(context, "Movie submitted! Awaiting Admin approval in moderation queue.", Toast.LENGTH_LONG).show()
                                    android.os.Looper.loop()
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("upload_movie_btn")
                )
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun MetricCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.02f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextMuted, fontSize = 11.sp)
    }
}

// Convert numbers like 1420500 to 1.42M
fun formatMetric(num: Long): String {
    return when {
        num >= 1000000L -> String.format("%.2fM", num / 1000000f)
        num >= 1000L -> String.format("%.1fK", num / 1000f)
        else -> num.toString()
    }
}
