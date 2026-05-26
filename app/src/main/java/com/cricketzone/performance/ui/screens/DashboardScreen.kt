package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.cricketzone.performance.ui.components.RoleBadge
import com.cricketzone.performance.ui.components.StatCard
import com.cricketzone.performance.ui.theme.AmberAccent
import com.cricketzone.performance.ui.theme.CricketGreen
import com.cricketzone.performance.ui.theme.SkyBlue
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.RoleHelper

@Composable
fun DashboardScreen(viewModel: CricketViewModel) {
    val players by viewModel.players.collectAsState()
    val grounds by viewModel.grounds.collectAsState()
    val performances by viewModel.performances.collectAsState()

    androidx.compose.runtime.LaunchedEffect(Unit) {
        viewModel.load()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Welcome header
        item {
            Box(Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(24.dp)) {
                Column {
                    Text("Cricket Zone", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary)
                    Text("Welcome, ${AuthManager.profile?.fullName ?: ""}",
                        style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    RoleBadge(AuthManager.role)
                }
            }
        }

        // Info card for viewers
        if (RoleHelper.isViewer()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        "You have read-only access. Contact admin to upgrade.",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        // 2. Stats row
        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), 
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Players", players.size.toString(), Icons.Default.Person, CricketGreen, Modifier.weight(1f))
                StatCard("Grounds", grounds.size.toString(), Icons.Default.LocationOn, SkyBlue, Modifier.weight(1f))
                StatCard("Matches", performances.size.toString(), Icons.Default.List, AmberAccent, Modifier.weight(1f))
            }
        }

        // 3. Last 5 performances
        item {
            Text("Recent Performances", style = MaterialTheme.typography.titleMedium, 
                modifier = Modifier.padding(horizontal = 16.dp))
        }

        items(performances.sortedByDescending { it.matchDate }.take(5)) { perf ->
            val playerName = players.find { it.id == perf.playerId }?.name ?: "Unknown"
            ListItem(
                modifier = Modifier.padding(horizontal = 8.dp),
                headlineContent = { Text("$playerName vs ${perf.opposition}") },
                supportingContent = { Text("${perf.runs} runs | ${perf.wickets} wkts") },
                trailingContent = { Text(perf.matchDate) }
            )
        }
    }
}
