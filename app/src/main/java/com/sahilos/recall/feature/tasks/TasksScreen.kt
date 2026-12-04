package com.sahilos.recall.feature.tasks
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.draw.clip
import com.sahilos.recall.core.designsystem.theme.priorityAccentColor
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahilos.recall.core.designsystem.components.RecallAppHeader
import com.sahilos.recall.core.designsystem.components.TranslucentCard
import com.sahilos.recall.domain.model.*
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    contentPadding: PaddingValues,
    viewModel: TasksViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(state.bannerMessage) {
        val message = state.bannerMessage ?: return@LaunchedEffect
        val actionLabel = if (state.lastDeletedTaskId != null) "Undo" else null
        val result = snackbarHostState.showSnackbar(
            message = message,
            actionLabel = actionLabel,
            duration = SnackbarDuration.Short
        )
        if (result == SnackbarResult.ActionPerformed) viewModel.onUndoDelete()
        viewModel.onConsumeBanner()
    }
    state.editorDraft?.let { draft ->
        TaskEditorDialog(
            draft = draft,
            onTitleChanged = viewModel::onDraftTitleChanged,
            onDescriptionChanged = viewModel::onDraftDescriptionChanged,
            onCategoryChanged = viewModel::onDraftCategoryChanged,
            onPriorityChanged = viewModel::onDraftPriorityChanged,
            onStatusChanged = viewModel::onDraftStatusChanged,
            onDueAtChanged = viewModel::onDraftDueAtChanged,
            onDismiss = viewModel::onDismissEditor,
            onSave = viewModel::onSaveTask,
            onDelete = draft.id?.let { id -> { viewModel.onDeleteTask(id); viewModel.onDismissEditor() } },
            zoneId = viewModel.clockZoneId(),
            today = viewModel.today()
        )
    }
    Box(modifier = Modifier.fillMaxSize().padding(contentPadding)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RecallAppHeader(modifier = Modifier.padding(top = 12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { viewModel.onOpenTrash() }) {
                        BadgedBox(
                            badge = {
                                if (state.deletedTasks.isNotEmpty()) {
                                    Badge { Text("${state.deletedTasks.size}") }
                                }
                            }
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Trash")
                        }
                    }
                    Box {
                        IconButton(onClick = { sortMenuExpanded = true }) {
                        Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort tasks")
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        TaskSort.entries.forEach { opt ->
                            DropdownMenuItem(
                                text = { Text(opt.label) },
                                onClick = { viewModel.onSelectSort(opt); sortMenuExpanded = false }
                            )
                        }
                    }
                }
                }
            }
            if (state.isTrashOpen) {
                ModalBottomSheet(onDismissRequest = { viewModel.onDismissTrash() }) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tasks Trash (${state.deletedTasks.size})", style = MaterialTheme.typography.titleLarge)
                            if (state.deletedTasks.isNotEmpty()) {
                                TextButton(onClick = { viewModel.onEmptyTaskTrash() }) {
                                    Text("Empty Trash", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                        if (state.deletedTasks.isEmpty()) {
                            Text(
                                "Trash is empty.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 24.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 380.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(state.deletedTasks, key = { it.id }) { task ->
                                    TranslucentCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = task.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(onClick = { viewModel.onRestoreFromTrash(task.id) }) {
                                                Text("Restore")
                                            }
                                            TextButton(onClick = { viewModel.onDeleteTaskPermanently(task.id) }) {
                                                Text("Delete", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (state.searchQuery.isEmpty()) {
                            Text("Search tasks", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchQueryChanged,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onSearchQueryChanged("") }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
            ViewFilterRow(state.selectedFilter, viewModel::onSelectFilter)
            CategoryFilterRow(state.selectedFilter, viewModel::onSelectFilter)
            if (state.tasks.isEmpty() && !state.isLoading) {
                val isSearching = state.searchQuery.isNotBlank()
                val isFiltered = state.selectedFilter != TaskFilter.All
                TranslucentCard(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            when {
                                isSearching -> "No matches"
                                isFiltered -> "No tasks in this view"
                                else -> "No tasks yet"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            when {
                                isSearching -> "Try a different search."
                                isFiltered -> "Try another view or filter."
                                else -> "Tap + to capture your first task."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (isSearching) {
                            TextButton(onClick = { viewModel.onSearchQueryChanged("") }) { Text("Clear search") }
                        } else if (isFiltered) {
                            TextButton(onClick = { viewModel.onSelectFilter(TaskFilter.All) }) { Text("Show all tasks") }
                        } else {
                            TextButton(onClick = { viewModel.onOpenCreateTask() }) { Text("Create task") }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(state.tasks, key = { it.id }) { task ->
                        TaskRowCard(
                            task = task,
                            onToggleDone = { viewModel.onToggleTaskCompleted(task) },
                            onEdit = { viewModel.onOpenEditTask(task) },
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { viewModel.onOpenCreateTask() },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add task")
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}
@Composable
private fun ViewFilterRow(selectedFilter: TaskFilter, onSelectFilter: (TaskFilter) -> Unit) {
    val views = listOf(
        "All" to TaskFilter.All,
        "Inbox" to TaskFilter.Inbox,
        "Today" to TaskFilter.Today,
        "Upcoming" to TaskFilter.Upcoming,
        "Overdue" to TaskFilter.Overdue,
        "Completed" to TaskFilter.Completed,
        "Cancelled" to TaskFilter.Cancelled
    )
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        views.forEach { (label, filter) ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onSelectFilter(filter) },
                label = { Text(label) }
            )
        }
    }
}
@Composable
private fun CategoryFilterRow(selectedFilter: TaskFilter, onSelectFilter: (TaskFilter) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TaskCategory.entries.forEach { cat ->
            val f = TaskFilter.ByCategory(cat)
            FilterChip(
                selected = selectedFilter == f,
                onClick = { onSelectFilter(if (selectedFilter == f) TaskFilter.All else f) },
                label = { Text(cat.displayName) }
            )
        }
    }
}
@Composable
private fun TaskRowCard(
    task: Task,
    onToggleDone: () -> Unit,
    onEdit: () -> Unit
) {
    val isDone = task.status == TaskStatus.DONE
    val accent = priorityAccentColor(task.priority)
    TranslucentCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onEdit)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isDone) accent.copy(alpha = 0.35f) else accent)
            )
            Checkbox(checked = isDone, onCheckedChange = { onToggleDone() })
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TaskMetaBadgeRow(task = task)
            }
        }
    }
}
