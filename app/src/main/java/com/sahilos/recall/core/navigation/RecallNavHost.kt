package com.sahilos.recall.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sahilos.recall.feature.home.HomeScreen
import com.sahilos.recall.feature.tasks.TasksScreen
import com.sahilos.recall.feature.tasks.TasksViewModel

@Composable
fun RecallNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues,
    openQuickAddTrigger: Int,
    onRequestQuickAdd: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = RecallRoute.Home.route
    ) {
        composable(RecallRoute.Home.route) {
            HomeScreen(
                contentPadding = contentPadding,
                onQuickAddTask = {
                    onRequestQuickAdd()
                    navController.navigate(RecallRoute.Tasks.route) {
                        popUpTo(RecallRoute.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onOpenTasks = {
                    navController.navigate(RecallRoute.Tasks.route) {
                        popUpTo(RecallRoute.Home.route) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable(RecallRoute.Tasks.route) {
            val viewModel: TasksViewModel = hiltViewModel()
            LaunchedEffect(openQuickAddTrigger) {
                if (openQuickAddTrigger > 0) viewModel.onOpenCreateTask()
            }
            TasksScreen(contentPadding = contentPadding, viewModel = viewModel)
        }
    }
}
