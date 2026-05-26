package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cricketzone.performance.data.model.UserProfile
import com.cricketzone.performance.ui.viewmodel.AdminViewModel
import com.cricketzone.performance.util.Role

@Composable
fun AdminUsersScreen(viewModel: AdminViewModel) {
    val users by viewModel.users.collectAsState()
    val pendingUsers by viewModel.pendingUsers.collectAsState()
    var selectedUser by remember { mutableStateOf<UserProfile?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (pendingUsers.isNotEmpty()) {
            item {
                Surface(
                    color = Color(0xFFFFF8E1),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Text(
                        "${pendingUsers.size} contributor(s) waiting for approval",
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFF57F17),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            
            items(pendingUsers) { user ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1).copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                            Text(user.email, style = MaterialTheme.typography.bodySmall)
                            Text("Country: ${user.assignedCountry}", style = MaterialTheme.typography.labelSmall)
                        }
                        Row {
                            IconButton(onClick = { viewModel.approveUser(user.uid) }) {
                                Icon(Icons.Default.Check, contentDescription = "Approve", tint = Color(0xFF2E7D32))
                            }
                            IconButton(onClick = { viewModel.rejectUser(user.uid) }) {
                                Icon(Icons.Default.Close, contentDescription = "Reject", tint = Color(0xFFC62828))
                            }
                        }
                    }
                }
            }
            
            item { HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp)) }
        }

        item {
            Text("User Management (All Countries)", style = MaterialTheme.typography.headlineSmall)
        }
        
        items(users.filter { it.status == "approved" }) { user ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.titleMedium)
                        Text(user.email, style = MaterialTheme.typography.bodySmall)
                        val subText = if (user.role == Role.CONTRIBUTOR) "Role: ${user.role} (${user.assignedCountry})" else "Role: ${user.role}"
                        Text(subText, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Row {
                        IconButton(onClick = { selectedUser = user }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { viewModel.delete(user.uid) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }
        }
    }

    selectedUser?.let { user: UserProfile ->
        EditUserDialog(
            user = user,
            onDismiss = { selectedUser = null },
            onConfirm = { updatedUser: UserProfile ->
                viewModel.update(updatedUser)
                selectedUser = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUserDialog(user: UserProfile, onDismiss: () -> Unit, onConfirm: (UserProfile) -> Unit) {
    var role by remember { mutableStateOf(user.role) }
    var country by remember { mutableStateOf(user.assignedCountry) }
    var expanded by remember { mutableStateOf(false) }
    val roles = listOf(Role.VIEWER, Role.CONTRIBUTOR, Role.ADMIN)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit User Role") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("User: ${user.fullName}", style = MaterialTheme.typography.bodyLarge)
                
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = role,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Role") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        roles.forEach { r ->
                            DropdownMenuItem(
                                text = { Text(r) },
                                onClick = {
                                    role = r
                                    expanded = false
                                }
                            )
                        }
                    }
                }
                
                if (role == Role.CONTRIBUTOR) {
                    OutlinedTextField(
                        value = country,
                        onValueChange = { country = it },
                        label = { Text("Country (Required for Contributor)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(user.copy(role = role, assignedCountry = country)) },
                enabled = role != Role.CONTRIBUTOR || country.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
