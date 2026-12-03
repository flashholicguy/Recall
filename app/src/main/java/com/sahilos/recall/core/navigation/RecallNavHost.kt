package com.sahilos.recall.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.zIndex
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
    val tasksViewModel: TasksViewModel = hiltViewModel()
    LaunchedEffect(pendingQuickAdd, currentRoute) {
        if (pendingQuickAdd && currentRoute == RecallRoute.Tasks.route) {
            tasksViewModel.onOpenCreateTask()
            onConsumeQuickAdd()
        }
    }

    val isHome = currentRoute == RecallRoute.Home.route
    val isTasks = currentRoute == RecallRoute.Tasks.route
    val isBrain = currentRoute == RecallRoute.Brain.route

    Box(modifier = Modifier.fillMaxSize()) {
        if (isHome) {
            Box(modifier = Modifier.fillMaxSize().zIndex(1f)) {
                HomeScreen(
                    contentPadding = contentPadding,
                    onQuickAddTask = {
                        onRequestQuickAdd()
                        onSelectRoute(RecallRoute.Tasks.route)
                    },
                    onOpenTasks = { onSelectRoute(RecallRoute.Tasks.route) }
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(if (isTasks) 1f else 0f)
                .alpha(if (isTasks) 1f else 0f)
        ) {
            TasksScreen(contentPadding = contentPadding, viewModel = tasksViewModel)
        }
        if (isBrain) {
            Box(modifier = Modifier.fillMaxSize().zIndex(1f)) {
                IdeasScreen(contentPadding = contentPadding)
            }
        }
    }
}
