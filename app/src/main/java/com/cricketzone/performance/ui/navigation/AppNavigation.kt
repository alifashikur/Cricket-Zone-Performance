package com.cricketzone.performance.ui.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cricketzone.performance.ui.screens.*
import com.cricketzone.performance.ui.viewmodel.AuthState
import com.cricketzone.performance.ui.viewmodel.AuthViewModel
import com.cricketzone.performance.ui.viewmodel.CricketViewModel
import com.cricketzone.performance.ui.viewmodel.AdminViewModel
import com.cricketzone.performance.util.AuthManager
import com.cricketzone.performance.util.Role

sealed class NavItem(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : NavItem("dashboard", "Home", Icons.Default.Home)
    object Players : NavItem("players", "Players", Icons.Default.Person)
    object Grounds : NavItem("grounds", "Grounds", Icons.Default.LocationOn)
    object Matches : NavItem("matches", "Matches", Icons.Default.List)
    object Analysis : NavItem("analysis", "Analysis", Icons.Default.BarChart)
    object Admin : NavItem("admin", "Admin", Icons.Default.Settings)
}

@Composable
fun AppNavigation(authVm: AuthViewModel) {
    val nav = rememberNavController()
    val vm: CricketViewModel = viewModel()
    val adminVm: AdminViewModel = viewModel()
    val authState by authVm.state.collectAsStateWithLifecycle()
    val userProfile by AuthManager.userProfile.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        authVm.restore()
    }
    
    LaunchedEffect(userProfile) {
        if (userProfile != null) {
            vm.load()
            adminVm.load()
        }
    }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                val currentRoute = nav.currentBackStackEntry?.destination?.route
                if (currentRoute == "login" || currentRoute == "register") {
                    nav.navigate("dashboard") {
                        popUpTo(nav.graph.id) { inclusive = true }
                    }
                }
            }
            is AuthState.Idle -> {
                if (userProfile == null) {
                    val currentRoute = nav.currentBackStackEntry?.destination?.route
                    if (currentRoute != "login" && currentRoute != "register") {
                         nav.navigate("login") {
                            popUpTo(nav.graph.id) { inclusive = true }
                        }
                    }
                }
            }
            else -> {}
        }
    }

    NavHost(
        navController = nav, 
        startDestination = if (AuthManager.isLoggedIn) "dashboard" else "login",
        enterTransition = { fadeIn(tween(220)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(220)) },
        exitTransition = { fadeOut(tween(180)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(180)) },
        popEnterTransition = { fadeIn(tween(220)) + slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(220)) },
        popExitTransition = { fadeOut(tween(180)) + slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(180)) }
    ) {
        composable("login") { LoginScreen(nav, authVm) }
        composable("register") { RegisterScreen(nav, authVm) }
        composable("dashboard") { MainScaffold(nav, vm, adminVm, authVm) { DashboardScreen(vm) } }
        composable("players") { MainScaffold(nav, vm, adminVm, authVm) { PlayersScreen(vm) } }
        composable("grounds") { MainScaffold(nav, vm, adminVm, authVm) { GroundsScreen(vm) } }
        composable("matches") { MainScaffold(nav, vm, adminVm, authVm) { MatchesScreen(vm) } }
        composable("analysis") { MainScaffold(nav, vm, adminVm, authVm) { AnalysisScreen(vm) } }
        composable("admin") { MainScaffold(nav, vm, adminVm, authVm) { AdminUsersScreen(adminVm) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    nav: NavController,
    vm: CricketViewModel,
    adminVm: AdminViewModel,
    authVm: AuthViewModel,
    content: @Composable () -> Unit
) {
    val cur by nav.currentBackStackEntryAsState()
    val route = cur?.destination?.route
    val userProfile by AuthManager.userProfile.collectAsStateWithLifecycle()
    val notifications by adminVm.notifications.collectAsStateWithLifecycle()
    
    val items = remember(userProfile) {
        buildList {
            addAll(listOf(NavItem.Dashboard, NavItem.Players, NavItem.Grounds, NavItem.Matches, NavItem.Analysis))
            if (AuthManager.role == Role.ADMIN) add(NavItem.Admin)
        }
    }

    val currentTitle = items.find { it.route == route }?.label ?: "Cricket Zone"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(currentTitle) },
                actions = {
                    IconButton(onClick = { authVm.signOut() }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                items.forEach { item ->
                    val selected = route == item.route
                    val scale by animateFloatAsState(if (selected) 1.1f else 1f, tween(200), label = "navScale")
                    
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (route != item.route) {
                                nav.navigate(item.route) {
                                    launchSingleTop = true
                                    popUpTo("dashboard") { saveState = true }
                                }
                            }
                        },
                        icon = {
                            Box(Modifier.scale(scale)) {
                                if (item == NavItem.Admin) {
                                    val unread = notifications.count { it.status == "unread" }
                                    BadgedBox(badge = { if (unread > 0) Badge { Text("$unread") } }) {
                                        Icon(item.icon, null)
                                    }
                                } else {
                                    Icon(item.icon, null)
                                }
                            }
                        },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.padding(padding)) { content() }
    }
}
