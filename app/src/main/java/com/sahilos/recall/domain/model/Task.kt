package com.sahilos.recall.domain.model
import java.util.UUID
data class Task(
    val id: UUID = UUID.randomUUID(),
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.PERSONAL,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val status: TaskStatus = TaskStatus.INBOX,
    /** Deadline. Hard: only this makes a task Overdue. */
    val dueAtEpochMs: Long? = null,
    /** When you plan to work on it. Soft: drives Today/Upcoming + reminder trigger (scheduledAt ?: dueAt). Never makes a task Overdue. */
    val scheduledAtEpochMs: Long? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val completedAtEpochMs: Long? = null,
    val isDeleted: Boolean = false
)
