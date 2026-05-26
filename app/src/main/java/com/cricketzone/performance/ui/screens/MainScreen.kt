package com.cricketzone.performance.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Role

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(rootNavController: NavController, viewModel: CricketViewModel) {
    val navController = rememberNavController()
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Players", "Grounds", "Stats", "Analysis")
    val icons = listOf(Icons.Default.Person, Icons.Default.Place, Icons.Default.List, Icons.Default.Info)

    LaunchedEffect(Unit) {
        viewModel.load()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cricket Zone") },
                actions = {
                    if (AuthManager.role == Role.ADMIN) {
                        IconButton(onClick = { rootNavController.navigate("admin") }) {
                            Icon(Icons.Default.Settings, contentDescription = "Admin")
                        }
                    }
                    IconButton(onClick = { 
                        AuthManager.clear()
                        rootNavController.navigate("login") {
                            popUpTo(0)
                        }
                    }) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedItem == index,
                        onClick = {
                            selectedItem = index
                            navController.navigate(item.lowercase()) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "players",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("players") { PlayerListScreen(viewModel) }
            composable("grounds") { GroundListScreen(viewModel) }
            composable("stats") { PerformanceListScreen(viewModel) }
            composable("analysis") { AnalysisScreen(viewModel) }
        }
    }
}
