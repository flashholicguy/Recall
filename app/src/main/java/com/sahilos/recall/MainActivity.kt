package com.sahilos.recall

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sahilos.recall.core.designsystem.theme.RecallTheme
import com.sahilos.recall.core.navigation.RecallRoute

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RecallTheme {
                RecallApp()
            }
        }
    }
}

@Composable
fun RecallApp() {
    val navController = rememberNavController()
    val destinations = listOf(RecallRoute.Home, RecallRoute.Tasks, RecallRoute.Brain)
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    Scaffold(
        bottomBar = {
            NavigationBar {
                destinations.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = { navController.navigate(dest.route) },
                        icon = { Text(dest.label.first().toString()) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = RecallRoute.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(RecallRoute.Home.route) { Text("Home - coming soon") }
            composable(RecallRoute.Tasks.route) { Text("Tasks - coming soon") }
            composable(RecallRoute.Brain.route) { Text("Brain - coming soon") }
        }
    }
}
