package com.sahilos.recall.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahilos.recall.core.designsystem.components.TranslucentCard
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.feature.ideas.IdeaViewModel

@Composable
fun HomeScreen(
    contentPadding: PaddingValues,
    onQuickAddTask: () -> Unit,
    onOpenTasks: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
    ideaViewModel: IdeaViewModel = hiltViewModel()
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val captureText by ideaViewModel.captureText.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        ideaViewModel.snackbarEvents.collect { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Recall", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Remember less. Do more.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(onClick = onQuickAddTask) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Quick Add")
                    }
                }
            }

            item {
                TranslucentCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Quick Capture", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(
                            value = captureText,
                            onValueChange = ideaViewModel::onCaptureTextChanged,
                            placeholder = {
                                Text("Capture anything... your second brain will remember it")
                            },
                            shape = RoundedCornerShape(14.dp),
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(
                                onClick = ideaViewModel::onSaveCapturedIdea,
                                enabled = captureText.isNotBlank()
                            ) {
                                Text("Save")
                            }
                        }
                    }
                }
            }

            item {
                TranslucentCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Completion Progress", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${summary.completedCount}/${summary.totalCount} done",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        LinearProgressIndicator(
                            progress = { summary.completionProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            if (summary.overdueTasks.isNotEmpty()) {
                item { Text("Overdue (${summary.overdueTasks.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error) }
                items(summary.overdueTasks, key = { "overdue_${it.id}" }) { task ->
                    DashboardTaskItem(task = task, onToggleDone = { viewModel.onToggleTaskDone(task) }, onOpenTasks = onOpenTasks)
                }
            }

            item { Text("Today (${summary.todayTasks.size})", style = MaterialTheme.typography.titleMedium) }
            if (summary.todayTasks.isEmpty()) {
                item {
                    TranslucentCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No tasks scheduled or due today.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(summary.todayTasks, key = { "today_${it.id}" }) { task ->
                    DashboardTaskItem(task = task, onToggleDone = { viewModel.onToggleTaskDone(task) }, onOpenTasks = onOpenTasks)
                }
            }

            if (summary.upcomingTasks.isNotEmpty()) {
                item { Text("Upcoming (${summary.upcomingTasks.size})", style = MaterialTheme.typography.titleMedium) }
                items(summary.upcomingTasks.take(5), key = { "upcoming_${it.id}" }) { task ->
                    DashboardTaskItem(task = task, onToggleDone = { viewModel.onToggleTaskDone(task) }, onOpenTasks = onOpenTasks)
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}

@Composable
private fun DashboardTaskItem(task: Task, onToggleDone: () -> Unit, onOpenTasks: () -> Unit) {
    val isDone = task.status == TaskStatus.DONE
    TranslucentCard(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Checkbox(checked = isDone, onCheckedChange = { onToggleDone() })
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${task.category.displayName} • ${task.priority.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onOpenTasks) { Text("View") }
        }
    }
}
