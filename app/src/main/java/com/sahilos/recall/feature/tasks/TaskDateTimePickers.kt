package com.sahilos.recall.feature.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecallDatePickerModal(
    initialEpochMs: Long?,
    onDateSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val zoneId = ZoneId.systemDefault()
    val currentTime = initialEpochMs?.let {
        Instant.ofEpochMilli(it).atZone(zoneId).toLocalTime()
    } ?: LocalTime.of(9, 0)
    val state = rememberDatePickerState(initialSelectedDateMillis = initialEpochMs)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { utcMs ->
                    val pickedDate = Instant.ofEpochMilli(utcMs).atZone(ZoneOffset.UTC).toLocalDate()
                    onDateSelected(pickedDate.atTime(currentTime).atZone(zoneId).toInstant().toEpochMilli())
                }
                onDismiss()
            }) { Text("OK") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    ) { DatePicker(state = state) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecallTimePickerModal(
    initialEpochMs: Long,
    onTimeSelected: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val zoneId = ZoneId.systemDefault()
    val zoned = Instant.ofEpochMilli(initialEpochMs).atZone(zoneId)
    val state = rememberTimePickerState(initialHour = zoned.hour, initialMinute = zoned.minute)

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Select Reminder Time", style = MaterialTheme.typography.titleMedium)
                TimePicker(state = state)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(onClick = {
                        val updated = zoned.toLocalDate().atTime(state.hour, state.minute).atZone(zoneId).toInstant().toEpochMilli()
                        onTimeSelected(updated)
                        onDismiss()
                    }) { Text("Set Time") }
                }
            }
        }
    }
}
