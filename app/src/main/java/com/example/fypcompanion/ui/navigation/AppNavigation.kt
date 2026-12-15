package com.example.fypcompanion.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.fypcompanion.ui.dashboard.DashboardScreen
import com.example.fypcompanion.ui.meetings.MeetingsScreen
import com.example.fypcompanion.ui.milestones.MilestonesScreen
import com.example.fypcompanion.ui.more.MoreScreen
import com.example.fypcompanion.ui.notes.NotesScreen
import com.example.fypcompanion.ui.profile.ProfileScreen
import com.example.fypcompanion.ui.resources.ResourcesScreen
import com.example.fypcompanion.ui.risks.RisksScreen

private data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val destinations = listOf(
    TopLevelDestination("dashboard", "Dashboard", Icons.Filled.Home),
    TopLevelDestination("milestones", "Milestones", Icons.Filled.CheckCircle),
    TopLevelDestination("meetings", "Meetings", Icons.Filled.DateRange),
    TopLevelDestination("notes", "Notes", Icons.Filled.Edit),
    TopLevelDestination("more", "More", Icons.Filled.MoreVert)
)

// Screens reached from the More tab; the More tab stays highlighted while on them.
private val moreRoutes = setOf("risks", "resources", "profile")

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route ||
                            (destination.route == "more" && currentRoute in moreRoutes),
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") { DashboardScreen(onOpenProfile = { navController.navigate("profile") }) }
            composable("milestones") { MilestonesScreen() }
            composable("meetings") { MeetingsScreen() }
            composable("notes") { NotesScreen() }
            composable("more") { MoreScreen(onNavigate = { navController.navigate(it) }) }
            composable("risks") { RisksScreen() }
            composable("resources") { ResourcesScreen() }
            composable("profile") { ProfileScreen() }
        }
    }
}

@Composable
private fun PlaceholderScreen(name: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("$name - coming soon")
    }
}
