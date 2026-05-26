package com.cricketzone.performance.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val LightColors = lightColorScheme(
  primary = CricketGreen, onPrimary = Color.White,
  primaryContainer = Color(0xFFA5D6A7), onPrimaryContainer = Color(0xFF002200),
  secondary = SkyBlue, onSecondary = Color.White,
  secondaryContainer = Color(0xFFB3E5FC),
  tertiary = AmberAccent,
  background = Color(0xFFF9FBF9),
  surface = Color.White
)
val DarkColors = darkColorScheme(
  primary = CricketGreenLight, onPrimary = Color(0xFF003300),
  primaryContainer = Color(0xFF1B5E20), onPrimaryContainer = Color(0xFFA5D6A7),
  secondary = Color(0xFF4FC3F7),
  background = Color(0xFF0D1B0E),
  surface = Color(0xFF121F13)
)

@Composable fun CricketZoneTheme(content: @Composable () -> Unit) {
  val dark = isSystemInDarkTheme()
  val colorScheme = when {
    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val ctx = LocalContext.current
      if (dark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
    }
    dark -> DarkColors
    else -> LightColors
  }
  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
