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
import com.cricketzone.performance.data.model.Player
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.RoleHelper

@Composable
fun PlayerListScreen(viewModel: CricketViewModel) {
    val players by viewModel.players.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            if (RoleHelper.canAdd()) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Player")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(players) { player ->
                PlayerItem(player, onDelete = { viewModel.deletePlayer(player.id, player.country) })
            }
        }

        if (showAddDialog) {
            AddPlayerDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { player ->
                    viewModel.addPlayer(player)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun PlayerItem(player: Player, onDelete: () -> Unit) {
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
                Text(text = player.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "${player.country} | ${player.battingStyle}", style = MaterialTheme.typography.bodySmall)
            }
            if (RoleHelper.canEdit(player.country)) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
fun AddPlayerDialog(onDismiss: () -> Unit, onConfirm: (Player) -> Unit) {
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var battingStyle by remember { mutableStateOf("") }
    var bowlingStyle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Player") },
        text = {
            Column {
                TextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                TextField(value = country, onValueChange = { country = it }, label = { Text("Country") })
                TextField(value = battingStyle, onValueChange = { battingStyle = it }, label = { Text("Batting Style") })
                TextField(value = bowlingStyle, onValueChange = { bowlingStyle = it }, label = { Text("Bowling Style") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(Player(name = name, country = country, battingStyle = battingStyle, bowlingStyle = bowlingStyle))
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
