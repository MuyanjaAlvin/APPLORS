package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.data.model.OfflineDownload
import com.example.ui.components.GlassmorphicCard
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel
import com.example.ui.viewmodel.UserType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: CinemaViewModel,
    onPlayOfflineMovie: (Movie) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userType by viewModel.currentUserType.collectAsState()
    val offlineDownloads by viewModel.offlineDownloads.collectAsState()
    val allMovies by viewModel.allMovies.collectAsState()

    var cellularStreamingAllowed by remember { mutableStateOf(false) }
    var smartDownloadsEnabled by remember { mutableStateOf(true) }
    var pushAlertsEnabled by remember { mutableStateOf(true) }

    var subtitleSize by remember { mutableStateOf("Medium") } // Small, Medium, Large
    var subtitleColor by remember { mutableStateOf("Yellow") } // White, Yellow, Green

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Streaming Preferences",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Customize subtitle aesthetics, manage offline downloaded videos, configure cellular data parameters, and toggle profile modes.",
            fontSize = 13.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        // --- OFFLINE DOWNLOADS MANAGER ---
        Text("Offline Downloads Manager (${offlineDownloads.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        if (offlineDownloads.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.02f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No Offline Downloads Saved", color = TextMuted, fontSize = 13.sp)
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                offlineDownloads.forEach { dl ->
                    DownloadItemRow(
                        download = dl,
                        onPlay = {
                            val movie = allMovies.firstOrNull { it.id == dl.movieId }
                            if (movie != null) {
                                onPlayOfflineMovie(movie)
                            } else {
                                Toast.makeText(context, "Movie source file not found.", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDelete = {
                            viewModel.removeDownload(dl.movieId)
                            Toast.makeText(context, "Download deleted", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // --- SUBTITLE STYLES ---
        Text("Subtitle Appearance Settings", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            // Text Size
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Subtitle Text Size", color = Color.White, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Small", "Medium", "Large").forEach { size ->
                        val isSel = subtitleSize == size
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) PrimaryRed else Color.White.copy(alpha = 0.05f))
                                .clickable { subtitleSize = size }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(size, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }

            Divider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))

            // Color Selection
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Subtitle Text Color", color = Color.White, fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("White", "Yellow", "Green").forEach { col ->
                        val isSel = subtitleColor == col
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) PrimaryRed else Color.White.copy(alpha = 0.05f))
                                .clickable { subtitleColor = col }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(col, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- DATA AND STREAMING SETTINGS ---
        Text("Data & Connection Controls", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            // Cellular Toggle
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Stream on Cellular Networks", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Allow streaming video when connected to mobile networks.", color = TextMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = cellularStreamingAllowed,
                    onCheckedChange = { cellularStreamingAllowed = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryRed, checkedTrackColor = PrimaryRed.copy(alpha = 0.5f))
                )
            }

            Divider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))

            // Smart Downloads
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Smart Auto Downloads", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Automatically download next episodes of watched series over Wi-Fi.", color = TextMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = smartDownloadsEnabled,
                    onCheckedChange = { smartDownloadsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryRed, checkedTrackColor = PrimaryRed.copy(alpha = 0.5f))
                )
            }

            Divider(color = BorderColor, modifier = Modifier.padding(vertical = 4.dp))

            // Notifications Alert
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Push Notification Alerts", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text("Receive trending prediction pushes and new content arrivals.", color = TextMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = pushAlertsEnabled,
                    onCheckedChange = { pushAlertsEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PrimaryRed, checkedTrackColor = PrimaryRed.copy(alpha = 0.5f))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- DEV SELECTOR REDUNDANCY ---
        Text("Active System Profile Mode", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            Text("Logged in as Profile: ${userType.name}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Switch your role to GUEST, SUBSCRIBER, CREATOR or ADMIN to inspect how content behaves across the system.", color = TextMuted, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val roles = listOf(UserType.GUEST, UserType.SUBSCRIBER, UserType.CREATOR, UserType.ADMIN)
                roles.forEach { role ->
                    val isSelected = userType == role
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 2.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) PrimaryRed else Color.White.copy(alpha = 0.05f))
                            .clickable {
                                viewModel.switchUserType(role)
                                Toast.makeText(context, "Mode Set: ${role.name}", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(role.name.substring(0, minOf(role.name.length, 4)), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        // Legal Policy Footer
        Text(
            text = "KACINEMA Stream v1.2.4 (Beta Build)\nDeveloped securely in AI Studio • Privacy • Terms of Use",
            color = TextMuted,
            fontSize = 11.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun DownloadItemRow(
    download: OfflineDownload,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.02f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(download.title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            
            if (download.status == "Downloading") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = download.progress / 100f,
                        color = PrimaryRed,
                        trackColor = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.width(100.dp).height(6.dp).clip(RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${download.progress}%", color = PrimaryRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Text("Completed • ${download.size}", color = LaserCyan, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row {
            if (download.status == "Completed") {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Filled.PlayCircle, contentDescription = "Play Downloaded Video", tint = Color.White)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete Download", tint = PrimaryRed)
            }
        }
    }
}
