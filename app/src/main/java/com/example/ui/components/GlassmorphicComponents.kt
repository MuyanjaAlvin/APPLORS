package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassySurface
import com.example.ui.theme.PrimaryRed

@Composable
fun GlassmorphicCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    backgroundColor: Color = GlassySurface.copy(alpha = 0.75f),
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape)
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
fun GlassmorphicRow(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.White.copy(alpha = 0.1f),
    backgroundColor: Color = GlassySurface.copy(alpha = 0.6f),
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderColor, shape)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        content = content
    )
}

@Composable
fun ShimmerLoader(
    modifier: Modifier = Modifier,
    width: Dp = 120.dp,
    height: Dp = 180.dp,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp)
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerTranslate"
    )

    val shimmerColors = listOf(
        Color.White.copy(alpha = 0.05f),
        Color.White.copy(alpha = 0.15f),
        Color.White.copy(alpha = 0.05f)
    )

    Box(
        modifier = modifier
            .size(width, height)
            .clip(shape)
            .drawBehind {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = shimmerColors,
                        start = androidx.compose.ui.geometry.Offset(translateAnim - 300f, translateAnim - 300f),
                        end = androidx.compose.ui.geometry.Offset(translateAnim, translateAnim)
                    )
                )
            }
            .border(1.dp, Color.White.copy(alpha = 0.05f), shape)
    )
}

@Composable
fun GlowingGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: List<Color> = listOf(PrimaryRed, Color(0xFF9E070F))
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(),
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(
                brush = Brush.horizontalGradient(colors = if (enabled) colors else listOf(Color.Gray.copy(alpha = 0.3f), Color.Gray.copy(alpha = 0.2f)))
            ),
        shape = RoundedCornerShape(25.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = if (enabled) Color.White else Color.White.copy(alpha = 0.5f)
            )
        }
    }
}

// Generate an elegant procedural visual background based on unique seeds
fun getProceduralGradient(seed: String): Brush {
    val colors = when (seed) {
        "g1" -> listOf(Color(0xFF1E3C72), Color(0xFF2A5298)) // Indigo & Navy
        "g2" -> listOf(Color(0xFFE50914), Color(0xFFFF4D4D)) // Vivid Crimson & Coral
        "g3" -> listOf(Color(0xFFDA4453), Color(0xFF89216B)) // Plum Romance
        "g4" -> listOf(Color(0xFFF3904F), Color(0xFF3B4371)) // Sunset Amber
        "g5" -> listOf(Color(0xFF11998e), Color(0xFF38ef7d)) // Emerald City
        "g6" -> listOf(Color(0xFF8E2DE2), Color(0xFF4A00E0)) // Royal Purple
        "g7" -> listOf(Color(0xFF434343), Color(0xFF000000)) // Steel Noir
        "g8" -> listOf(Color(0xFF120C17), Color(0xFF2B1055)) // Nebula Violet
        "g9" -> listOf(Color(0xFF051937), Color(0xFF004D7A)) // Deep Space Blue
        else -> listOf(Color(0xFF1C1B1F), Color(0xFF2E2D32)) // Charcoal base
    }
    return Brush.verticalGradient(colors)
}
