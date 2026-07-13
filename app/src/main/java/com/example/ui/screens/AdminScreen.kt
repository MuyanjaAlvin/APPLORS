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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Movie
import com.example.ui.components.GlassmorphicCard
import com.example.ui.components.GlowingGradientButton
import com.example.ui.theme.*
import com.example.ui.viewmodel.CinemaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    viewModel: CinemaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val allMovies by viewModel.allMovies.collectAsState()

    // Moderation queue are movies which are not yet approved
    val unapprovedMovies = allMovies.filter { !it.isApproved }

    var alertNotificationText by remember { mutableStateOf("") }
    var couponCode by remember { mutableStateOf("") }
    var couponDiscount by remember { mutableStateOf("15") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianDark)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "KACINEMA Command Center",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Platform administrative controls, content moderation queues, system alert broadcasts, and coupon deployment.",
            fontSize = 13.sp,
            color = TextMuted,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        // --- PLATFORM STATISTICS ROW ---
        Text("Platform Key Metrics", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                label = "Active Streams",
                value = "12.4K",
                icon = Icons.Filled.LiveTv,
                color = PrimaryRed,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Stripe Revenue",
                value = "$48.9K",
                icon = Icons.Filled.MonetizationOn,
                color = ElectricGold,
                modifier = Modifier.weight(1f)
            )
            MetricCard(
                label = "Unapproved Queue",
                value = unapprovedMovies.size.toString(),
                icon = Icons.Filled.FactCheck,
                color = LaserCyan,
                modifier = Modifier.weight(1f)
            )
        }

        // --- CONTENT MODERATION QUEUE ---
        Text("Content Moderation Queue (${unapprovedMovies.size})", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        if (unapprovedMovies.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.02f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = "Clear", tint = Color.Green, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("All Clear!", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text("No outstanding creator uploads require review today.", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                unapprovedMovies.forEach { movie ->
                    ModerationCard(
                        movie = movie,
                        onApprove = {
                            viewModel.approveMovie(movie.id)
                            Toast.makeText(context, "'${movie.title}' Approved and deployed to home feed!", Toast.LENGTH_LONG).show()
                        },
                        onReject = {
                            viewModel.rejectMovie(movie.id)
                            Toast.makeText(context, "'${movie.title}' Rejected and removed.", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- SYSTEM ALERTS AND NOTIFICATION PANEL ---
        Text("Deploy Global System Alert", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            Text("Broadcast Message", fontSize = 13.sp, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = alertNotificationText,
                onValueChange = { alertNotificationText = it },
                placeholder = { Text("e.g. Server maintenance tonight or new Gemini feature rolled out...", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).testTag("alert_broadcast_field")
            )
            GlowingGradientButton(
                text = "Push Broadcast Alert",
                onClick = {
                    if (alertNotificationText.isNotEmpty()) {
                        Toast.makeText(context, "Global Notification Pushed: '$alertNotificationText'", Toast.LENGTH_LONG).show()
                        alertNotificationText = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("push_alert_btn")
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- COUPON CREATOR ---
        Text("Coupon Deployment Console", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(bottom = 12.dp))

        GlassmorphicCard(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = couponCode,
                onValueChange = { couponCode = it },
                label = { Text("Coupon Promo Code") },
                placeholder = { Text("e.g. VIPCHRISTMAS", color = TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = couponDiscount,
                onValueChange = { couponDiscount = it },
                label = { Text("Discount Percentage (%)") },
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryRed, focusedLabelColor = PrimaryRed),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            )

            GlowingGradientButton(
                text = "Deploy Promotional Coupon",
                onClick = {
                    if (couponCode.isNotEmpty()) {
                        Toast.makeText(context, "Promo code '$couponCode' activated with $couponDiscount% discount!", Toast.LENGTH_LONG).show()
                        couponCode = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("deploy_coupon_btn")
            )
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
fun ModerationCard(
    movie: Movie,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.02f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(movie.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Genre: ${movie.genre} • ${movie.duration}", color = TextMuted, fontSize = 12.sp)
                Text("Creator: ${movie.creatorName}", color = MaterialTheme.colorScheme.secondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(movie.description, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, maxLines = 2)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(60.dp, 90.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(com.example.ui.components.getProceduralGradient(movie.imageUrl))
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onReject,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, PrimaryRed),
                modifier = Modifier.padding(end = 8.dp)
            ) {
                Text("Reject", color = PrimaryRed, fontSize = 12.sp)
            }

            Button(
                onClick = onApprove,
                colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                modifier = Modifier.testTag("approve_btn_${movie.id}")
            ) {
                Text("Approve Title", color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
