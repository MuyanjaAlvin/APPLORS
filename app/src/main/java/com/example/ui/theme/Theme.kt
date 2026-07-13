package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = PrimaryRed,
    secondary = ElectricGold,
    tertiary = LaserCyan,
    background = ObsidianDark,
    surface = CharcoalSlate,
    surfaceVariant = GlassySurface,
    onPrimary = TextLight,
    onSecondary = ObsidianDark,
    onBackground = TextLight,
    onSurface = TextLight,
    onSurfaceVariant = TextMuted
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = true, // Force Dark theme by default for cinematic streaming layout
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve branded KACINEMA Crimson Obsidian identity
  content: @Composable () -> Unit,
) {
  val colorScheme = DarkColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
