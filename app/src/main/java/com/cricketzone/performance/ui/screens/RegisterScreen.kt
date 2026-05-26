package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.cricketzone.performance.ui.viewmodel.AuthState
import com.cricketzone.performance.ui.viewmodel.AuthViewModel
import com.cricketzone.performance.util.AppData
import com.cricketzone.performance.util.Role
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavController, viewModel: AuthViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(Role.VIEWER) }
    var selectedCountry by remember { mutableStateOf("") }
    var countryExpanded by remember { mutableStateOf(false) }
    
    // Modes: 0 = Standard, 1 = Contributor, 2 = Admin
    var registrationMode by remember { mutableStateOf(0) }
    
    var showVerifyDialog by remember { mutableStateOf(false) }
    var verifyCodeInput by remember { mutableStateOf("") }
    var targetMode by remember { mutableStateOf(0) }

    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val countries = AppData.COUNTRIES

    LaunchedEffect(state) {
        if (state is AuthState.Success || state is AuthState.PendingApproval) {
            navController.navigate("login") {
                popUpTo("register") { inclusive = true }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Create Account", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Select your role to continue", fontSize = 14.sp, color = Color.Gray)
            
            Spacer(modifier = Modifier.height(24.dp))

            // Three Selection Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                // Standard Tab
                TabButton(
                    text = "Standard",
                    isSelected = registrationMode == 0,
                    activeColor = MaterialTheme.colorScheme.primary,
                    onClick = { registrationMode = 0; selectedRole = Role.VIEWER; selectedCountry = "" },
                    modifier = Modifier.weight(1f)
                )
                // Contributor Tab
                TabButton(
                    text = "Contrib",
                    isSelected = registrationMode == 1,
                    activeColor = Color(0xFFF57F17),
                    onClick = { 
                        targetMode = 1
                        showVerifyDialog = true 
                    },
                    modifier = Modifier.weight(1f)
                )
                // Admin Tab
                TabButton(
                    text = "Admin",
                    isSelected = registrationMode == 2,
                    activeColor = Color(0xFFC62828),
                    onClick = { 
                        targetMode = 2
                        showVerifyDialog = true 
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Role Badge Info
            val badgeBg = when(registrationMode) {
                1 -> Color(0xFFFFF8E1)
                2 -> Color(0xFFFFEBEE)
                else -> MaterialTheme.colorScheme.primaryContainer
            }
            val badgeText = when(registrationMode) {
                1 -> "CONTRIBUTOR MODE ACTIVE"
                2 -> "ADMIN MODE ACTIVE"
                else -> "VIEWER MODE ACTIVE"
            }
            val badgeColor = when(registrationMode) {
                1 -> Color(0xFFF57F17)
                2 -> Color(0xFFC62828)
                else -> MaterialTheme.colorScheme.primary
            }

            Surface(
                color = badgeBg,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(badgeText, color = badgeColor, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            if (registrationMode == 1) {
                // Fixed Country List for Contributors
                Spacer(modifier = Modifier.height(12.dp))
                ExposedDropdownMenuBox(
                    expanded = countryExpanded,
                    onExpandedChange = { countryExpanded = !countryExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = if (selectedCountry.isEmpty()) "Select Country" else selectedCountry,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Assigned Country") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = countryExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = countryExpanded,
                        onDismissRequest = { countryExpanded = false }
                    ) {
                        countries.forEach { country ->
                            DropdownMenuItem(
                                text = { Text(country) },
                                onClick = {
                                    selectedCountry = country
                                    countryExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            if (state is AuthState.Loading) {
                CircularProgressIndicator()
            } else {
                Button(
                    onClick = { 
                        if (registrationMode == 1 && selectedCountry.isEmpty()) {
                            scope.launch { snackbarHostState.showSnackbar("Please select a country") }
                        } else {
                            viewModel.signUp(email, password, name, selectedRole, selectedCountry) 
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = badgeColor)
                ) {
                    Text("Register as ${selectedRole.replace("head_", "").uppercase()}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            
            TextButton(onClick = { navController.popBackStack() }) {
                Text("Back to Login")
            }
        }

        if (showVerifyDialog) {
            AlertDialog(
                onDismissRequest = { showVerifyDialog = false },
                title = { Text(if (targetMode == 1) "Contributor Verification" else "Admin Verification") },
                text = {
                    Column {
                        Text("Enter the secret code to unlock this role.")
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = verifyCodeInput,
                            onValueChange = { verifyCodeInput = it },
                            label = { Text("Secret Code") },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val code = if (targetMode == 1) "CRICKET_CONTRIB_2024" else "CRICKET_ADMIN_2024"
                        if (verifyCodeInput == code) {
                            registrationMode = targetMode
                            selectedRole = if (targetMode == 1) Role.CONTRIBUTOR else Role.ADMIN
                            showVerifyDialog = false
                            verifyCodeInput = ""
                        } else {
                            scope.launch { snackbarHostState.showSnackbar("Incorrect secret code!") }
                        }
                    }) {
                        Text("Verify")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showVerifyDialog = false }) { Text("Cancel") }
                }
            )
        }
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, activeColor: Color, onClick: () -> Unit, modifier: Modifier) {
    Box(
        modifier = modifier
            .background(
                if (isSelected) activeColor else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, 
            fontWeight = FontWeight.Bold, 
            fontSize = 13.sp,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
        )
    }
}
