package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cricketzone.performance.data.model.Performance
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AuthManager

@Composable
fun PerformanceListScreen(viewModel: CricketViewModel) {
    val performances by viewModel.performances.collectAsState()
    val players by viewModel.players.collectAsState()
    val grounds by viewModel.grounds.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Performance")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(performances) { perf ->
                val playerName = players.find { it.id == perf.playerId }?.name ?: "Unknown Player"
                val groundName = grounds.find { it.id == perf.groundId }?.name ?: "Unknown Ground"
                PerformanceItem(perf, playerName, groundName, onDelete = { viewModel.deletePerformance(perf.id) })
            }
        }

        if (showAddDialog) {
            AddPerformanceDialog(
                players = players,
                grounds = grounds,
                onDismiss = { showAddDialog = false },
                onConfirm = { perf ->
                    viewModel.addPerformance(perf)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun PerformanceItem(perf: Performance, playerName: String, groundName: String, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = "$playerName at $groundName", style = MaterialTheme.typography.titleMedium)
                Text(text = "Runs: ${perf.runs} (${perf.ballsFaced}) | Wickets: ${perf.wickets}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Date: ${perf.matchDate} | Format: ${perf.format}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPerformanceDialog(
    players: List<com.cricketzone.performance.data.model.Player>,
    grounds: List<com.cricketzone.performance.data.model.Ground>,
    onDismiss: () -> Unit,
    onConfirm: (Performance) -> Unit
) {
    var selectedPlayerId by remember { mutableStateOf("") }
    var selectedGroundId by remember { mutableStateOf("") }
    var runs by remember { mutableStateOf("") }
    var ballsFaced by remember { mutableStateOf("") }
    var wickets by remember { mutableStateOf("") }
    var matchDate by remember { mutableStateOf("") }
    var opposition by remember { mutableStateOf("") }
    var format by remember { mutableStateOf("T20") }
    
    var playerExpanded by remember { mutableStateOf(false) }
    var groundExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Performance") },
        text = {
            Column {
                ExposedDropdownMenuBox(
                    expanded = playerExpanded,
                    onExpandedChange = { playerExpanded = !playerExpanded }
                ) {
                    TextField(
                        value = players.find { it.id == selectedPlayerId }?.name ?: "Select Player",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = playerExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = playerExpanded,
                        onDismissRequest = { playerExpanded = false }
                    ) {
                        players.forEach { player ->
                            DropdownMenuItem(
                                text = { Text(player.name) },
                                onClick = {
                                    selectedPlayerId = player.id
                                    playerExpanded = false
                                }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = groundExpanded,
                    onExpandedChange = { groundExpanded = !groundExpanded }
                ) {
                    TextField(
                        value = grounds.find { it.id == selectedGroundId }?.name ?: "Select Ground",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groundExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = groundExpanded,
                        onDismissRequest = { groundExpanded = false }
                    ) {
                        grounds.forEach { ground ->
                            DropdownMenuItem(
                                text = { Text(ground.name) },
                                onClick = {
                                    selectedGroundId = ground.id
                                    groundExpanded = false
                                }
                            )
                        }
                    }
                }
                TextField(value = runs, onValueChange = { runs = it }, label = { Text("Runs") })
                TextField(value = ballsFaced, onValueChange = { ballsFaced = it }, label = { Text("Balls Faced") })
                TextField(value = wickets, onValueChange = { wickets = it }, label = { Text("Wickets") })
                TextField(value = matchDate, onValueChange = { matchDate = it }, label = { Text("Date (YYYY-MM-DD)") })
                TextField(value = opposition, onValueChange = { opposition = it }, label = { Text("Opposition") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(Performance(
                    playerId = selectedPlayerId,
                    groundId = selectedGroundId,
                    runs = runs.toIntOrNull() ?: 0,
                    ballsFaced = ballsFaced.toIntOrNull() ?: 0,
                    wickets = wickets.toIntOrNull() ?: 0,
                    matchDate = matchDate,
                    opposition = opposition,
                    format = format
                ))
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
