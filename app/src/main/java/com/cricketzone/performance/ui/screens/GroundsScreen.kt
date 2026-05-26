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
import com.cricketzone.performance.data.model.Ground
import com.cricketzone.performance.ui.components.CricketCard
import com.cricketzone.performance.ui.components.PitchTypeChip
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AppData
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Role
import com.cricketzone.performance.util.RoleHelper

@Composable
fun GroundsScreen(viewModel: CricketViewModel) {
    LaunchedEffect(Unit) { viewModel.load() }
    val grounds by viewModel.grounds.collectAsStateWithLifecycle()
    var showDialog by remember { mutableStateOf(false) }
    var editGround by remember { mutableStateOf<Ground?>(null) }

    Scaffold(
        floatingActionButton = {
            if (RoleHelper.canAdd()) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editGround = null
                        showDialog = true
                    },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text("Add Ground") }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            items(grounds) { g ->
                CricketCard(
                    modifier = Modifier.padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(g.name, style = MaterialTheme.typography.titleLarge)
                        Text("${g.city}, ${g.country}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    PitchTypeChip(pitchType = g.pitchType)

                    if (RoleHelper.canEdit(g.country)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = {
                                editGround = g
                                showDialog = true
                            }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { viewModel.deleteGround(g.id, g.country) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddEditGroundDialog(
                ground = editGround,
                onDismiss = { showDialog = false },
                onConfirm = { g ->
                    if (editGround == null) viewModel.addGround(g)
                    else viewModel.updateGround(g)
                    showDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditGroundDialog(
    ground: Ground?,
    onDismiss: () -> Unit,
    onConfirm: (Ground) -> Unit
) {
    var name by remember { mutableStateOf(ground?.name ?: "") }
    var city by remember { mutableStateOf(ground?.city ?: "") }
    var country by remember { mutableStateOf(if (AuthManager.role == Role.CONTRIBUTOR) AuthManager.country else ground?.country ?: AppData.COUNTRIES[0]) }
    var pitchType by remember { mutableStateOf(ground?.pitchType ?: AppData.PITCH_TYPES[0]) }
    
    var countryExpanded by remember { mutableStateOf(false) }
    var pitchExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (ground == null) "Add Ground" else "Edit Ground") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
                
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
                    expanded = pitchExpanded,
                    onExpandedChange = { pitchExpanded = !pitchExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = pitchType,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pitch Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = pitchExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = pitchExpanded, onDismissRequest = { pitchExpanded = false }) {
                        AppData.PITCH_TYPES.forEach { type ->
                            DropdownMenuItem(text = { Text(type) }, onClick = { pitchType = type; pitchExpanded = false })
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotBlank()) {
                    onConfirm(ground?.copy(name = name, city = city, country = country, pitchType = pitchType)
                        ?: Ground(name = name, city = city, country = country, pitchType = pitchType))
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
