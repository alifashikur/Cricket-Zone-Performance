package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cricketzone.performance.data.model.Performance
import com.cricketzone.performance.ui.components.CricketCard
import com.cricketzone.performance.ui.components.FormatChip
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AppData
import com.cricketzone.performance.util.RoleHelper

@Composable
fun MatchesScreen(viewModel: CricketViewModel) {
    LaunchedEffect(Unit) { viewModel.load() }
    val performances by viewModel.performances.collectAsStateWithLifecycle()
    val players by viewModel.players.collectAsStateWithLifecycle()
    val grounds by viewModel.grounds.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            if (RoleHelper.canAdd()) {
                ExtendedFloatingActionButton(
                    onClick = { showDialog = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Add Match") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            items(performances) { perf ->
                val player = players.find { it.id == perf.playerId }
                val playerName = player?.name ?: "Unknown"
                val groundName = grounds.find { it.id == perf.groundId }?.name ?: "Unknown"
                val playerCountry = player?.country ?: ""
                
                CricketCard(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("$playerName vs ${perf.opposition}", style = MaterialTheme.typography.titleMedium)
                                FormatChip(format = perf.format)
                            }
                            Text("$groundName | ${perf.matchDate}", style = MaterialTheme.typography.bodySmall)
                            Text("Runs: ${perf.runs} (${perf.ballsFaced}) | Wkts: ${perf.wickets}", style = MaterialTheme.typography.bodyMedium)
                        }
                        
                        if (RoleHelper.canEdit(playerCountry)) {
                            IconButton(onClick = { viewModel.deletePerformance(perf.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddMatchDialog(
                players = players,
                grounds = grounds,
                onDismiss = { showDialog = false },
                onConfirm = { perf ->
                    viewModel.addPerformance(perf)
                    showDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMatchDialog(
    players: List<com.cricketzone.performance.data.model.Player>,
    grounds: List<com.cricketzone.performance.data.model.Ground>,
    onDismiss: () -> Unit,
    onConfirm: (Performance) -> Unit
) {
    var selectedPlayer by remember { mutableStateOf(players.firstOrNull()) }
    var selectedGround by remember { mutableStateOf(grounds.firstOrNull()) }
    var matchDate by remember { mutableStateOf("2024-01-01") }
    var opposition by remember { mutableStateOf("") }
    var format by remember { mutableStateOf(AppData.MATCH_FORMATS[0]) }
    var runs by remember { mutableStateOf("0") }
    var balls by remember { mutableStateOf("0") }
    var wkts by remember { mutableStateOf("0") }

    var playerExpanded by remember { mutableStateOf(false) }
    var groundExpanded by remember { mutableStateOf(false) }
    var formatExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Match Performance") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Player Selection
                ExposedDropdownMenuBox(
                    expanded = playerExpanded,
                    onExpandedChange = { playerExpanded = !playerExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedPlayer?.name ?: "Select Player",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Player") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = playerExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = playerExpanded, onDismissRequest = { playerExpanded = false }) {
                        players.forEach { p ->
                            DropdownMenuItem(text = { Text(p.name) }, onClick = { selectedPlayer = p; playerExpanded = false })
                        }
                    }
                }

                // Ground Selection
                ExposedDropdownMenuBox(
                    expanded = groundExpanded,
                    onExpandedChange = { groundExpanded = !groundExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedGround?.name ?: "Select Ground",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Ground") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groundExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = groundExpanded, onDismissRequest = { groundExpanded = false }) {
                        grounds.forEach { g ->
                            DropdownMenuItem(text = { Text(g.name) }, onClick = { selectedGround = g; groundExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = matchDate, onValueChange = { matchDate = it }, label = { Text("Date (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = opposition, onValueChange = { opposition = it }, label = { Text("Opposition") }, modifier = Modifier.fillMaxWidth())

                // Format Selection
                ExposedDropdownMenuBox(
                    expanded = formatExpanded,
                    onExpandedChange = { formatExpanded = !formatExpanded }
                ) {
                    OutlinedTextField(
                        value = format,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Format") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = formatExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = formatExpanded, onDismissRequest = { formatExpanded = false }) {
                        AppData.MATCH_FORMATS.forEach { f ->
                            DropdownMenuItem(text = { Text(f) }, onClick = { format = f; formatExpanded = false })
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = runs, onValueChange = { if(it.all { c -> c.isDigit() }) runs = it }, label = { Text("Runs") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = balls, onValueChange = { if(it.all { c -> c.isDigit() }) balls = it }, label = { Text("Balls") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = wkts, onValueChange = { if(it.all { c -> c.isDigit() }) wkts = it }, label = { Text("Wkts") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (selectedPlayer != null && selectedGround != null) {
                    onConfirm(Performance(
                        playerId = selectedPlayer!!.id,
                        groundId = selectedGround!!.id,
                        matchDate = matchDate,
                        opposition = opposition,
                        format = format,
                        runs = runs.toIntOrNull() ?: 0,
                        ballsFaced = balls.toIntOrNull() ?: 0,
                        wickets = wkts.toIntOrNull() ?: 0
                    ))
                }
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
