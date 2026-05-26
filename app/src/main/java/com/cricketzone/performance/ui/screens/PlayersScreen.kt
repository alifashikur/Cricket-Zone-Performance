package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cricketzone.performance.data.model.Player
import com.cricketzone.performance.ui.components.CricketCard
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AppData
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Role
import com.cricketzone.performance.util.RoleHelper

@Composable
fun PlayersScreen(viewModel: CricketViewModel) {
    LaunchedEffect(Unit) { viewModel.load() }
    val players by viewModel.players.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var editPlayer by remember { mutableStateOf<Player?>(null) }

    Scaffold(
        floatingActionButton = {
            if (RoleHelper.canAdd()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editPlayer = null
                        showDialog = true
                    },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Add Player") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            items(players) { p ->
                CricketCard(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.name, style = MaterialTheme.typography.titleLarge)
                        Text(p.country, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    }
                    Text("${p.battingStyle} | ${p.bowlingStyle}", style = MaterialTheme.typography.bodySmall)

                    if (RoleHelper.canEdit(p.country)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = {
                                editPlayer = p
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { viewModel.deletePlayer(p.id, p.country) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddEditPlayerDialog(
                player = editPlayer,
                onDismiss = { showDialog = false },
                onConfirm = { p ->
                    if (editPlayer == null) viewModel.addPlayer(p)
                    else viewModel.updatePlayer(p)
                    showDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditPlayerDialog(
    player: Player?,
    onDismiss: () -> Unit,
    onConfirm: (Player) -> Unit
) {
    var name by remember { mutableStateOf(player?.name ?: "") }
    var country by remember { mutableStateOf(if (AuthManager.role == Role.CONTRIBUTOR) AuthManager.country else player?.country ?: AppData.COUNTRIES[0]) }
    var battingStyle by remember { mutableStateOf(player?.battingStyle ?: AppData.BATTING_STYLES[0]) }
    var bowlingStyle by remember { mutableStateOf(player?.bowlingStyle ?: AppData.BOWLING_STYLES[0]) }

    var countryExpanded by remember { mutableStateOf(false) }
    var batExpanded by remember { mutableStateOf(false) }
    var bowlExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (player == null) "Add Player" else "Edit Player") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(
                    expanded = countryExpanded && AuthManager.role != Role.CONTRIBUTOR,
                    onExpandedChange = { if (AuthManager.role != Role.CONTRIBUTOR) countryExpanded = !countryExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = country,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Country") },
                        trailingIcon = { if (AuthManager.role != Role.CONTRIBUTOR) ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    if (AuthManager.role != Role.CONTRIBUTOR) {
                        ExposedDropdownMenu(expanded = countryExpanded, onDismissRequest = { countryExpanded = false }) {
                            AppData.COUNTRIES.forEach { c ->
                                DropdownMenuItem(text = { Text(c) }, onClick = { country = c; countryExpanded = false })
                            }
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = batExpanded,
                    onExpandedChange = { batExpanded = !batExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = battingStyle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Batting Style") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = batExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = batExpanded, onDismissRequest = { batExpanded = false }) {
                        AppData.BATTING_STYLES.forEach { style ->
                            DropdownMenuItem(text = { Text(style) }, onClick = { battingStyle = style; batExpanded = false })
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = bowlExpanded,
                    onExpandedChange = { bowlExpanded = !bowlExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = bowlingStyle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Bowling Style") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = bowlExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = bowlExpanded, onDismissRequest = { bowlExpanded = false }) {
                        AppData.BOWLING_STYLES.forEach { style ->
                            DropdownMenuItem(text = { Text(style) }, onClick = { bowlingStyle = style; bowlExpanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onConfirm(player?.copy(name = name, country = country, battingStyle = battingStyle, bowlingStyle = bowlingStyle)
                        ?: Player(name = name, country = country, battingStyle = battingStyle, bowlingStyle = bowlingStyle))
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
