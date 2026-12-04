package com.sahilos.recall.feature.tasks
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import java.time.LocalTime
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.domain.model.TaskPriority
import com.sahilos.recall.domain.model.TaskStatus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
@Composable
fun TaskEditorDialog(
    draft: TaskEditorDraft,
    onTitleChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onCategoryChanged: (TaskCategory) -> Unit,
    onPriorityChanged: (TaskPriority) -> Unit,
    onStatusChanged: (TaskStatus) -> Unit,
    onDueAtChanged: (Long?) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onDelete: (() -> Unit)? = null,
    zoneId: ZoneId = ZoneId.systemDefault(),
    today: LocalDate = LocalDate.now(zoneId)
) {
    val tomorrow = today.plusDays(1)
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    if (showDatePicker) RecallDatePickerModal(draft.dueAtEpochMs, onDueAtChanged) { showDatePicker = false }
    if (showTimePicker && draft.dueAtEpochMs != null) RecallTimePickerModal(draft.dueAtEpochMs, onDueAtChanged) { showTimePicker = false }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this task?") },
            text = { Text("This cannot be undone from here. You can Undo from the snackbar.") },
            confirmButton = {
                DeleteTextButton(onClick = { showDeleteConfirm = false; onDelete?.invoke() })
            },
            dismissButton = {
                CancelTextButton(onClick = { showDeleteConfirm = false })
            }
        )
    }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(dismissOnClickOutside = false)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (draft.id == null) "New Task" else "Edit Task",
                    style = MaterialTheme.typography.titleLarge
                )
                OutlinedTextField(
                    value = draft.title,
                    onValueChange = onTitleChanged,
                    label = { Text("Title") },
                    singleLine = true,
                    isError = draft.errorMessage != null,
                    supportingText = {
                        draft.errorMessage?.let { Text(it) }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = draft.description,
                    onValueChange = onDescriptionChanged,
                    label = { Text("Description") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Due Date & Reminder", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val todayEveningMs = today.atTime(LocalTime.of(18, 0)).atZone(zoneId).toInstant().toEpochMilli()
                    val tomorrowMorningMs = tomorrow.atTime(LocalTime.of(9, 0)).atZone(zoneId).toInstant().toEpochMilli()
                    FilterChip(selected = draft.dueAtEpochMs == null, onClick = { onDueAtChanged(null) }, label = { Text("None") })
                    FilterChip(selected = draft.dueAtEpochMs == todayEveningMs, onClick = { onDueAtChanged(todayEveningMs) }, label = { Text("Today 6 PM") })
                    FilterChip(selected = draft.dueAtEpochMs == tomorrowMorningMs, onClick = { onDueAtChanged(tomorrowMorningMs) }, label = { Text("Tomorrow 9 AM") })
                    FilterChip(selected = false, onClick = { showDatePicker = true }, label = { Text("Pick Date") })
                    if (draft.dueAtEpochMs != null) {
                        FilterChip(selected = false, onClick = { showTimePicker = true }, label = { Text("Pick Time") })
                    }
                }
                draft.dueAtEpochMs?.let { dueMs ->
                    val fmt = DateTimeFormatter.ofPattern("EEE, MMM d • h:mm a")
                    Text(
                        text = "Scheduled: " + Instant.ofEpochMilli(dueMs).atZone(zoneId).format(fmt),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text("Priority", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskPriority.entries.forEach { priority ->
                        FilterChip(
                            selected = draft.priority == priority,
                            onClick = { onPriorityChanged(priority) },
                            label = { Text(priority.displayName) }
                        )
                    }
                }
                Text("Status", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskStatus.entries.forEach { status ->
                        FilterChip(
                            selected = draft.status == status,
                            onClick = { onStatusChanged(status) },
                            label = { Text(status.displayName) }
                        )
                    }
                }
                Text("Category", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TaskCategory.entries.forEach { category ->
                        FilterChip(
                            selected = draft.category == category,
                            onClick = { onCategoryChanged(category) },
                            label = { Text(category.displayName) }
                        )
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    if (draft.id != null && onDelete != null) {
                        DeleteTextButton(onClick = { showDeleteConfirm = true })
                    } else {
                        Text("")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CancelTextButton(onClick = onDismiss)
                        Button(onClick = onSave) { Text("Save") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeleteTextButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text("Delete", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun CancelTextButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text("Cancel") }
}
