package com.sahilos.recall.feature.tasks
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sahilos.recall.core.designsystem.theme.priorityAccentColor
import com.sahilos.recall.domain.model.Task
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
@Composable
fun TaskMetaBadgeRow(task: Task) {
    val accent = priorityAccentColor(task.priority)
    // Overdue = due date is BEFORE today (start-of-day), not due < now.
    // A task due today is due today, not overdue. Only dueAt counts, never scheduledAt.
    val zoneId = ZoneId.systemDefault()
    val startOfToday = java.time.LocalDate.now(zoneId).atStartOfDay(zoneId).toInstant().toEpochMilli()
    val isOverdue = task.dueAtEpochMs != null &&
        task.dueAtEpochMs < startOfToday &&
        !task.status.isTerminal
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        MetaPill(
            text = task.priority.displayName,
            containerColor = accent.copy(alpha = 0.16f),
            contentColor = accent
        )
        MetaPill(
            text = task.category.displayName,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        task.dueAtEpochMs?.let { epoch ->
            val fmt = DateTimeFormatter.ofPattern("MMM d, h:mm a")
            val label = Instant.ofEpochMilli(epoch).atZone(ZoneId.systemDefault()).format(fmt)
            if (isOverdue) {
                MetaPill(
                    text = "Overdue",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            MetaPill(
                text = label,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
    }
}
@Composable
private fun MetaPill(text: String, containerColor: Color, contentColor: Color) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Medium,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Ellipsis,
        color = contentColor,
        modifier = Modifier
            .background(containerColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}
