package com.cricketzone.performance.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cricketzone.performance.ui.viewmodel.SweetSpotData

@Composable fun ZoneCardsGrid(spots: List<SweetSpotData>) {
  val rows = spots.chunked(2)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    rows.forEach { row ->
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        row.forEach { spot ->
          val (bg, fg) = when (spot.zone) {
            "SWEET"   -> Pair(Color(0xFFE8F5E9), Color(0xFF1B5E20))
            "WEAK"    -> Pair(Color(0xFFFFEBEE), Color(0xFFB71C1C))
            else      -> Pair(Color(0xFFFFF8E1), Color(0xFFF57F17))
          }
          Card(modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = bg),
            border = BorderStroke(1.dp, fg.copy(0.3f))) {
            Column(Modifier.padding(12.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Text(spot.zone, style = MaterialTheme.typography.labelSmall,
                  color = fg, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Surface(color = fg.copy(0.12f), shape = RoundedCornerShape(4.dp)) {
                  Text(spot.pitchType.take(5), Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                    style = MaterialTheme.typography.labelSmall, color = fg)
                }
              }
              Spacer(Modifier.height(6.dp))
              Text(spot.groundName, style = MaterialTheme.typography.titleSmall, color = fg, maxLines = 1)
              Text(spot.city, style = MaterialTheme.typography.labelSmall, color = fg.copy(0.7f))
              HorizontalDivider(Modifier.padding(vertical = 6.dp), color = fg.copy(0.2f))
              Row {
                Column(Modifier.weight(1f)) {
                  Text("%.0f".format(spot.avgRuns), style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
                  Text("Avg", style = MaterialTheme.typography.labelSmall, color = fg.copy(0.6f))
                }
                Column(Modifier.weight(1f)) {
                  Text("${spot.highScore}", style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
                  Text("High", style = MaterialTheme.typography.labelSmall, color = fg.copy(0.6f))
                }
                Column(Modifier.weight(1f)) {
                  Text("${spot.matchCount}", style = MaterialTheme.typography.titleMedium, color = fg, fontWeight = FontWeight.Bold)
                  Text("Inn.", style = MaterialTheme.typography.labelSmall, color = fg.copy(0.6f))
                }
              }
            }
          }
        }
        if (row.size == 1) Spacer(Modifier.weight(1f))
      }
    }
  }
}
