package com.cricketzone.performance.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cricketzone.performance.util.Role

@Composable fun RoleBadge(role: String) {
  val (bg, fg, label) = when (role) {
    Role.ADMIN  -> Triple(MaterialTheme.colorScheme.errorContainer,     MaterialTheme.colorScheme.onErrorContainer,     "ADMIN")
    Role.CONTRIBUTOR -> Triple(MaterialTheme.colorScheme.tertiaryContainer,  MaterialTheme.colorScheme.onTertiaryContainer,  "CONTRIBUTOR")
    else          -> Triple(MaterialTheme.colorScheme.surfaceVariant,     MaterialTheme.colorScheme.onSurfaceVariant,     "VIEWER")
  }
  Surface(color = bg, shape = RoundedCornerShape(50)) {
    Text(label, Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
      style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = FontWeight.Bold)
  }
}

@Composable fun CricketCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed) 0.97f else 1f, spring(stiffness = Spring.StiffnessMediumLow), label = "scale")
  Card(
    modifier = modifier.scale(scale).fillMaxWidth(),
    shape = RoundedCornerShape(16.dp),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp, pressedElevation = 0.dp)
  ) { Column(Modifier.padding(16.dp)) { content() } }
}

@Composable fun StatCard(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
  Card(modifier = modifier, shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))) {
    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Icon(icon, null, tint = color, modifier = Modifier.size(24.dp))
      Spacer(Modifier.height(4.dp))
      Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
  }
}

@Composable fun FormatChip(format: String) {
  val (bg, fg) = when (format) {
    "Test" -> Pair(MaterialTheme.colorScheme.primaryContainer,   MaterialTheme.colorScheme.onPrimaryContainer)
    "ODI"  -> Pair(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
    "T20"  -> Pair(MaterialTheme.colorScheme.tertiaryContainer,  MaterialTheme.colorScheme.onTertiaryContainer)
    else   -> Pair(MaterialTheme.colorScheme.surfaceVariant,     MaterialTheme.colorScheme.onSurfaceVariant)
  }
  Surface(color = bg, shape = RoundedCornerShape(50)) {
    Text(format, Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      style = MaterialTheme.typography.labelSmall, color = fg)
  }
}

@Composable fun PitchTypeChip(pitchType: String) {
  val (bg, fg) = when (pitchType) {
    "Batting Paradise" -> Pair(MaterialTheme.colorScheme.primaryContainer,   MaterialTheme.colorScheme.onPrimaryContainer)
    "Helps Spinners"   -> Pair(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
    "Seam Friendly"    -> Pair(MaterialTheme.colorScheme.tertiaryContainer,  MaterialTheme.colorScheme.onTertiaryContainer)
    else               -> Pair(MaterialTheme.colorScheme.surfaceVariant,     MaterialTheme.colorScheme.onSurfaceVariant)
  }
  Surface(color = bg, shape = RoundedCornerShape(50)) {
    Text(pitchType, Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
      style = MaterialTheme.typography.labelSmall, color = fg)
  }
}
