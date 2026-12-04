package com.sahilos.recall
import com.sahilos.recall.core.designsystem.components.DoodleHomeIcon
import com.sahilos.recall.core.designsystem.components.DoodleTasksIcon
import com.sahilos.recall.core.designsystem.components.DoodleBrainIcon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backup
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sahilos.recall.core.designsystem.theme.RecallTheme
import com.sahilos.recall.core.navigation.RecallRoute
import com.sahilos.recall.core.navigation.RecallTabContainer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RecallTheme { RecallApp() } }
    }
}
@Composable
fun RecallApp() {
    var currentRoute by rememberSaveable { mutableStateOf(RecallRoute.Home.route) }
    var pendingQuickAdd by rememberSaveable { mutableStateOf(false) }
    val destinations = listOf(RecallRoute.Home, RecallRoute.Tasks, RecallRoute.Brain, RecallRoute.Backup)
    Scaffold(
        contentWindowInsets = WindowInsets.systemBars,
        bottomBar = {
            NavigationBar {
                destinations.forEach { dest ->
                    NavigationBarItem(
                        selected = currentRoute == dest.route,
                        onClick = { currentRoute = dest.route },
                        icon = { if (dest.route == RecallRoute.Home.route) DoodleHomeIcon() else if (dest.route == RecallRoute.Tasks.route) DoodleTasksIcon() else if (dest.route == RecallRoute.Brain.route) DoodleBrainIcon() else Icon(Icons.Default.Backup, contentDescription = null) },
                        label = { Text(dest.label) }
                    )
                }
            }
        }
    ) { padding ->
        RecallTabContainer(currentRoute = currentRoute, onSelectRoute = { currentRoute = it }, contentPadding = padding, pendingQuickAdd = pendingQuickAdd, onRequestQuickAdd = { pendingQuickAdd = true }, onConsumeQuickAdd = { pendingQuickAdd = false })
    }
}
