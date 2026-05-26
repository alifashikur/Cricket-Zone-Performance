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
import com.cricketzone.performance.data.model.Ground
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.RoleHelper

@Composable
fun GroundListScreen(viewModel: CricketViewModel) {
    val grounds by viewModel.grounds.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            if (RoleHelper.canAdd()) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Ground")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(grounds) { ground ->
                GroundItem(ground, onDelete = { viewModel.deleteGround(ground.id, ground.country) })
            }
        }

        if (showAddDialog) {
            AddGroundDialog(
                onDismiss = { showAddDialog = false },
                onConfirm = { ground ->
                    viewModel.addGround(ground)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun GroundItem(ground: Ground, onDelete: () -> Unit) {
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
                Text(text = ground.name, style = MaterialTheme.typography.titleMedium)
                Text(text = "${ground.city}, ${ground.country} | ${ground.pitchType}", style = MaterialTheme.typography.bodySmall)
            }
            if (RoleHelper.canEdit(ground.country)) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
fun AddGroundDialog(onDismiss: () -> Unit, onConfirm: (Ground) -> Unit) {
    var name by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var pitchType by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Ground") },
        text = {
            Column {
                TextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                TextField(value = city, onValueChange = { city = it }, label = { Text("City") })
                TextField(value = country, onValueChange = { country = it }, label = { Text("Country") })
                TextField(value = pitchType, onValueChange = { pitchType = it }, label = { Text("Pitch Type") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onConfirm(Ground(name = name, city = city, country = country, pitchType = pitchType))
            }) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
