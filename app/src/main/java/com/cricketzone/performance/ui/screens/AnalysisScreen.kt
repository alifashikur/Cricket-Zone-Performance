package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cricketzone.performance.ui.components.*
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.ui.viewmodel.PlayerAnalysis
import androidx.compose.foundation.shape.RoundedCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AnalysisScreen(vm: CricketViewModel) {
  LaunchedEffect(Unit) { vm.load() }
  val players by vm.players.collectAsStateWithLifecycle()
  var selId by remember { mutableStateOf<String?>(null) }
  var expanded by remember { mutableStateOf(false) }

  val perfState = vm.performances.collectAsStateWithLifecycle()
  val analysis = remember(selId, perfState.value) {
    selId?.let { vm.getFullAnalysis(it) }
  }

  Column(Modifier.fillMaxSize().padding(16.dp)) {

    // Player Dropdown
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
      OutlinedTextField(
        value = players.find { it.id == selId }?.name ?: "Select Player",
        onValueChange = {}, readOnly = true,
        label = { Text("Player") }, modifier = Modifier.fillMaxWidth().menuAnchor(),
        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }
      )
      ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        players.forEach { p ->
          DropdownMenuItem(text = { Text("${p.name} (${p.country})") },
            onClick = { selId = p.id; expanded = false })
        }
      }
    }

    Spacer(Modifier.height(16.dp))

    if (analysis == null) {
      Box(Modifier.fillMaxSize(), Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Icon(Icons.Default.BarChart, null, Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.primary.copy(0.3f))
          Spacer(Modifier.height(8.dp))
          Text("Select a player to view analysis",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    } else {
      LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {

        // Career Summary
        item {
          Text("Career Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Avg",    "%.1f".format(analysis.careerAvg), Icons.Default.TrendingUp,      MaterialTheme.colorScheme.primary,   Modifier.weight(1f))
            StatCard("SR",     "%.1f".format(analysis.careerSR),  Icons.Default.Speed,            MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
            StatCard("Runs",   "${analysis.totalRuns}",           Icons.Default.SportsCricket,    MaterialTheme.colorScheme.tertiary,  Modifier.weight(1f))
          }
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard("Fours",   "${analysis.totalFours}", Icons.Default.FlashOn,  MaterialTheme.colorScheme.primary,   Modifier.weight(1f))
            StatCard("Sixes",   "${analysis.totalSixes}", Icons.Default.Bolt,     MaterialTheme.colorScheme.error,     Modifier.weight(1f))
            StatCard("Grounds", "${analysis.sweetSpots.size}", Icons.Default.LocationOn, MaterialTheme.colorScheme.secondary, Modifier.weight(1f))
          }
        }

        // Visual Pitch Map
        item {
          Text("Ground Zone Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(8.dp))
          PitchMapRow(analysis.sweetSpots)
        }

        // Zone Grid Cards
        item {
          Text("Performance by Ground", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(8.dp))
          ZoneCardsGrid(analysis.sweetSpots)
        }

        // Last 10 Bar Chart
        item {
          Text("Last 10 Innings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(8.dp))
          Last10BarChart(analysis.last10)
        }

        // Pitch Type Horizontal Bar Chart
        item {
          Text("Avg by Pitch Type", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(8.dp))
          PitchTypeBarChart(analysis.byPitch)
        }

        // Format Breakdown
        item {
          Text("By Format", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Test","ODI","T20").forEach { fmt ->
              val avg = analysis.byFormat[fmt] ?: 0.0
              Card(Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                  FormatChip(fmt); Spacer(Modifier.height(6.dp))
                  Text("%.0f".format(avg), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                  Text("avg", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
            }
          }
        }

        // Insights Card
        item { InsightsCard(analysis) }
      }
    }
  }
}

@Composable fun InsightsCard(a: PlayerAnalysis) {
  val best    = a.sweetSpots.maxByOrNull { it.avgRuns }
  val worst   = a.sweetSpots.minByOrNull { it.avgRuns }
  val bestFmt = a.byFormat.maxByOrNull { it.value }
  Card(shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
    Column(Modifier.padding(16.dp)) {
      Text("Key Insights", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer)
      Spacer(Modifier.height(8.dp))
      if (best != null)    InsightRow(Icons.Default.EmojiEvents, "Best ground",    "${best.groundName}  (${"%.0f".format(best.avgRuns)} avg)")
      if (worst != null)   InsightRow(Icons.Default.Warning,     "Weakest ground", "${worst.groundName} (${"%.0f".format(worst.avgRuns)} avg)")
      if (bestFmt != null) InsightRow(Icons.Default.Star,        "Best format",    "${bestFmt.key} (${"%.0f".format(bestFmt.value)} avg)")
      InsightRow(Icons.Default.TrendingUp, "Career average", "${"%.1f".format(a.careerAvg)} per innings")
    }
  }
}

@Composable fun InsightRow(icon: ImageVector, label: String, value: String) {
  Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
    Icon(icon, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
    Spacer(Modifier.width(8.dp))
    Text("$label: ", style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f))
    Text(value, style = MaterialTheme.typography.bodySmall,
      fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
  }
}
