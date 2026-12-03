package com.sahilos.recall

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sahilos.recall.core.designsystem.theme.RecallTheme
import com.sahilos.recall.core.navigation.RecallNavHost
import com.sahilos.recall.core.navigation.RecallRoute
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        enableEdgeToEdge()
        setContent {
            RecallTheme {
                val navController = rememberNavController()
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = backStackEntry?.destination?.route
                var pendingQuickAdd by remember { mutableStateOf(false) }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentRoute == RecallRoute.Home.route,
                                onClick = {
                                    if (currentRoute != RecallRoute.Home.route) {
                                        navController.navigate(RecallRoute.Home.route) {
                                            popUpTo(RecallRoute.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == RecallRoute.Tasks.route,
                                onClick = {
                                    if (currentRoute != RecallRoute.Tasks.route) {
                                        navController.navigate(RecallRoute.Tasks.route) {
                                            popUpTo(RecallRoute.Home.route) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Tasks") },
                                label = { Text("Tasks") }
                            )
                        }
                    }
                ) { innerPadding ->
                    RecallNavHost(
                        navController = navController,
                        contentPadding = innerPadding,
                        pendingQuickAdd = pendingQuickAdd,
                        onRequestQuickAdd = { pendingQuickAdd = true },
                        onConsumeQuickAdd = { pendingQuickAdd = false }
                    )
                }
            }
        }
    }
}
