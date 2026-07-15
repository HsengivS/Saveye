package com.saveye.eyecare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.saveye.eyecare.ui.screens.HistoryScreen
import com.saveye.eyecare.ui.screens.SettingsScreen
import com.saveye.eyecare.ui.screens.StatsScreen
import com.saveye.eyecare.ui.screens.TimerScreen
import com.saveye.eyecare.ui.theme.SaveyeTheme
import dagger.hilt.android.AndroidEntryPoint

sealed class SaveyeDestination(val route: String, val label: String) {
    data object Timer : SaveyeDestination("timer", "Timer")
    data object History : SaveyeDestination("history", "History")
    data object Stats : SaveyeDestination("stats", "Stats")
    data object Settings : SaveyeDestination("settings", "Settings")
}

private val bottomNavDestinations = listOf(
    SaveyeDestination.Timer,
    SaveyeDestination.History,
    SaveyeDestination.Stats,
    SaveyeDestination.Settings
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SaveyeTheme {
                SaveyeApp()
            }
        }
    }
}

@Composable
private fun SaveyeApp() {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                bottomNavDestinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { NavigationIcon(destination) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = SaveyeDestination.Timer.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(SaveyeDestination.Timer.route) { TimerScreen() }
            composable(SaveyeDestination.History.route) { HistoryScreen() }
            composable(SaveyeDestination.Stats.route) { StatsScreen() }
            composable(SaveyeDestination.Settings.route) { SettingsScreen() }
        }
    }
}

@Composable
private fun NavigationIcon(destination: SaveyeDestination) {
    val icon = when (destination) {
        SaveyeDestination.Timer -> Icons.Filled.Timer
        SaveyeDestination.History -> Icons.Filled.History
        SaveyeDestination.Stats -> Icons.Filled.BarChart
        SaveyeDestination.Settings -> Icons.Filled.Settings
    }
    Icon(icon, contentDescription = destination.label)
}
