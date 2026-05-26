package com.cricketzone.performance.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cricketzone.performance.ui.viewmodel.SweetSpotData
import androidx.compose.foundation.BorderStroke

@Composable fun PitchMapRow(spots: List<SweetSpotData>) {
  LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    items(spots) { spot ->
      val zoneColor = when (spot.zone) {
        "SWEET"   -> Color(0xFF1B5E20)
        "WEAK"    -> Color(0xFFB71C1C)
        else      -> Color(0xFFF57F17)
      }
      Card(shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = zoneColor.copy(alpha = 0.08f)),
        border = BorderStroke(1.5.dp, zoneColor.copy(0.4f)),
        modifier = Modifier.width(150.dp)) {
        Column(Modifier.padding(12.dp)) {

          // Mini pitch canvas
          Canvas(Modifier.fillMaxWidth().height(90.dp)) {
            // Outfield
            drawCircle(color = zoneColor.copy(0.07f), radius = size.width * 0.46f,
              center = Offset(size.width * 0.5f, size.height * 0.5f))
            // Pitch strip
            drawRoundRect(color = Color(0xFFD4A574),
              size = Size(size.width * 0.35f, size.height * 0.85f),
              topLeft = Offset(size.width * 0.325f, size.height * 0.075f),
              cornerRadius = CornerRadius(6f))
            // Crease lines
            drawLine(Color(0xFF8B6914), Offset(size.width*0.325f, size.height*0.2f), Offset(size.width*0.675f, size.height*0.2f), 2f)
            drawLine(Color(0xFF8B6914), Offset(size.width*0.325f, size.height*0.8f), Offset(size.width*0.675f, size.height*0.8f), 2f)
            // Zone indicator circle center
            drawCircle(color = zoneColor, radius = 14f,
              center = Offset(size.width * 0.5f, size.height * 0.5f))
          }

          Spacer(Modifier.height(6.dp))
          Text(spot.groundName, style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold, maxLines = 1)
          Text(spot.city, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
          Spacer(Modifier.height(4.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(zoneColor))
            Spacer(Modifier.width(4.dp))
            Text(spot.zone, style = MaterialTheme.typography.labelSmall,
              color = zoneColor, fontWeight = FontWeight.Bold)
          }
          Text("Avg: ${"%.0f".format(spot.avgRuns)}", style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}
