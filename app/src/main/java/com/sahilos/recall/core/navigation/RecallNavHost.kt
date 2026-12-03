package com.sahilos.recall.core.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import com.sahilos.recall.feature.home.HomeScreen
import com.sahilos.recall.feature.ideas.IdeasScreen
import com.sahilos.recall.feature.tasks.TasksScreen
import com.sahilos.recall.feature.tasks.TasksViewModel

@Composable
fun RecallTabContainer(
    currentRoute: String,
    onSelectRoute: (String) -> Unit,
    contentPadding: PaddingValues,
    pendingQuickAdd: Boolean,
    onRequestQuickAdd: () -> Unit,
    onConsumeQuickAdd: () -> Unit
) {
    // FIX: Only create TasksViewModel when Tasks tab is actually visible.
    // Before: TasksScreen was always composed with alpha(0f) - invisible but alive + stealing touches.
    when (currentRoute) {
        RecallRoute.Home.route -> {
            HomeScreen(
                contentPadding = contentPadding,
                onQuickAddTask = {
                    onRequestQuickAdd()
                    onSelectRoute(RecallRoute.Tasks.route)
                },
                onOpenTasks = { onSelectRoute(RecallRoute.Tasks.route) }
            )
        }
        RecallRoute.Tasks.route -> {
            val tasksViewModel: TasksViewModel = hiltViewModel()
            LaunchedEffect(pendingQuickAdd) {
                if (pendingQuickAdd) {
                    tasksViewModel.onOpenCreateTask()
                    onConsumeQuickAdd()
                }
            }
            TasksScreen(contentPadding = contentPadding, viewModel = tasksViewModel)
        }
        RecallRoute.Brain.route -> {
            IdeasScreen(contentPadding = contentPadding)
        }
    }
}
