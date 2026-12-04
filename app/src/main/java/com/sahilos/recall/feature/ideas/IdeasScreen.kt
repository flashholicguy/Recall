package com.sahilos.recall.feature.ideas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.foundation.combinedClickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.height
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sahilos.recall.core.designsystem.components.TranslucentCard
import com.sahilos.recall.data.local.entity.IdeaEntity
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
@Composable
fun IdeasScreen(
    contentPadding: PaddingValues,
    viewModel: IdeaViewModel = hiltViewModel()
) {
    val ideas by viewModel.ideas.collectAsStateWithLifecycle()
    val captureText by viewModel.captureText.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    val filteredIdeas = if (searchQuery.isBlank()) ideas else ideas.filter { it.text.contains(searchQuery, ignoreCase = true) }
    var ideaToDelete by remember { mutableStateOf<IdeaEntity?>(null) }
    var ideaToEdit by remember { mutableStateOf<IdeaEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(Unit) {
        viewModel.snackbarEvents.collect { message ->
            if (message == "Idea deleted") {
                val result = snackbarHostState.showSnackbar(
                    message = message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) {
                    viewModel.onUndoDelete()
                }
            } else {
                snackbarHostState.showSnackbar(message = message)
            }
        }
    }
    if (ideaToDelete != null) {
        AlertDialog(
            onDismissRequest = { ideaToDelete = null },
            title = { Text("Delete this idea?") },
            text = { Text("You can undo this for a few seconds after deleting.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.onDeleteIdea(ideaToDelete!!)
                    ideaToDelete = null
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { ideaToDelete = null }) { Text("Cancel") }
            }
        )
    }
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New thought") },
            text = {
                OutlinedTextField(value = captureText, onValueChange = viewModel::onCaptureTextChanged, label = { Text("What's on your mind?") }, singleLine = false, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onSaveCapturedIdea(); showAddDialog = false }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
    if (ideaToEdit != null) {
        var editText by remember(ideaToEdit!!.id) { mutableStateOf(ideaToEdit!!.text) }
        AlertDialog(
            onDismissRequest = { ideaToEdit = null },
            title = { Text("Edit thought") },
            text = {
                OutlinedTextField(value = editText, onValueChange = { editText = it }, label = { Text("What's on your mind?") }, singleLine = false, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton(onClick = { viewModel.onUpdateIdea(ideaToEdit!!, editText); ideaToEdit = null }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { ideaToEdit = null }) { Text("Cancel") } }
        )
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search brain...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(50.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(56.dp)
            )
            Column(modifier = Modifier.padding(top = 4.dp)) {
                Text("Brain", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Captured thoughts, newest first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (filteredIdeas.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    TranslucentCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "${if (searchQuery.isBlank()) "Your second brain is empty" else "No matches"}",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "${if (searchQuery.isBlank()) "Use Quick Capture on Home to save any thought, link, or note." else "Try a different search."}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredIdeas, key = { it.id }) { idea ->
                        IdeaRowCard(
                            idea = idea,
                            nowEpochMs = viewModel.nowEpochMs(),
                            onTogglePin = { viewModel.onTogglePin(idea) },
                            onDelete = { ideaToDelete = idea },
                            onConvert = { viewModel.onConvertToTask(idea) },
                            onEdit = { ideaToEdit = idea }
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 16.dp)
        ) { Icon(Icons.Default.Add, contentDescription = "Add idea") }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }
}
@Composable
private fun IdeaRowCard(
    idea: IdeaEntity,
    nowEpochMs: Long,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onConvert: () -> Unit,
    onEdit: () -> Unit
) {
    val timestamp = remember(idea.createdAt) {
        val diff = nowEpochMs - idea.createdAt
        val mins = diff / 60000; val hours = mins / 60; val days = hours / 24
        when {
            mins < 1 -> "Just now"
            mins < 60 -> "${mins}m ago"
            hours < 24 -> "${hours}h ago"
            days < 7 -> "${days}d ago"
            else -> Instant.ofEpochMilli(idea.createdAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
        }
    }
    TranslucentCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (idea.isPinned) {
                    Text(
                        text = "PINNED",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = idea.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = timestamp,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            var showMenu by remember { mutableStateOf(false) }
            Row {
                IconButton(onClick = onTogglePin) {
                    Icon(
                        imageVector = if (idea.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = if (idea.isPinned) "Unpin idea" else "Pin idea",
                        tint = if (idea.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(
                            text = { Text("Edit") },
                            onClick = { showMenu = false; onEdit() },
                            leadingIcon = { Icon(Icons.Default.Edit, contentDescription = null) }
                        )
                        DropdownMenuItem(
                            text = { Text("Convert to task") },
                            onClick = { showMenu = false; onConvert() },
                            leadingIcon = { Icon(Icons.Default.TaskAlt, contentDescription = null) }
                        )
                        HorizontalDivider()
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = { showMenu = false; onDelete() },
                            leadingIcon = { Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error) }
                        )
                    }
                }
            }
        }
    }
}
