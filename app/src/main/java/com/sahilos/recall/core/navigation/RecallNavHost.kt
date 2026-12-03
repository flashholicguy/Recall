package com.sahilos.recall.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.sahilos.recall.feature.tasks.TasksScreen

@Composable
fun RecallNavHost(
    navController: NavHostController,
    contentPadding: PaddingValues
) {
    NavHost(
        navController = navController,
        startDestination = RecallRoute.Tasks.route
    ) {
        composable(RecallRoute.Tasks.route) {
            TasksScreen(contentPadding = contentPadding)
        }
    }
}
