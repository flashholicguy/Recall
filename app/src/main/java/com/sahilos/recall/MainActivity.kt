package com.sahilos.recall

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Window
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.FrameRateCategory
import androidx.compose.ui.Modifier
import androidx.compose.ui.preferredFrameRate
import androidx.core.content.ContextCompat
import com.sahilos.recall.core.designsystem.theme.RecallTheme
import com.sahilos.recall.core.navigation.RecallRoute
import com.sahilos.recall.core.navigation.RecallTabContainer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Dynamic refresh: system jo de wahi use karo, force mat karo
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setFrameRate(
                0f,
                Window.FrameRateCompatibility.FRAME_RATE_COMPATIBILITY_DEFAULT,
                Window.FrameRateChangeStrategy.FRAME_RATE_CHANGE_STRATEGY_ONLY_IF_SEAMLESS
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window.attributes.preferMinimalPostProcessing = false
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        enableEdgeToEdge()
        setContent {
            RecallTheme {
                var currentRoute by rememberSaveable { mutableStateOf(RecallRoute.Home.route) }
                var pendingQuickAdd by remember { mutableStateOf(false) }

                BackHandler(enabled = currentRoute != RecallRoute.Home.route) {
                    currentRoute = RecallRoute.Home.route
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize().preferredFrameRate(FrameRateCategory.High),
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentRoute == RecallRoute.Home.route,
                                onClick = { currentRoute = RecallRoute.Home.route },
                                icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                                label = { Text("Home") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == RecallRoute.Tasks.route,
                                onClick = { currentRoute = RecallRoute.Tasks.route },
                                icon = { Icon(Icons.Default.CheckCircle, contentDescription = "Tasks") },
                                label = { Text("Tasks") }
                            )
                            NavigationBarItem(
                                selected = currentRoute == RecallRoute.Brain.route,
                                onClick = { currentRoute = RecallRoute.Brain.route },
                                icon = { Icon(Icons.Default.Lightbulb, contentDescription = "Brain") },
                                label = { Text("Brain") }
                            )
                        }
                    }
                ) { innerPadding ->
                    RecallTabContainer(
                        currentRoute = currentRoute,
                        onSelectRoute = { currentRoute = it },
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
