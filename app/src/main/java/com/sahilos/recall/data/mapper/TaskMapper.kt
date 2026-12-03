package com.sahilos.recall.data.mapper

import com.sahilos.recall.data.local.entity.TaskEntity
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.domain.model.TaskPriority
import com.sahilos.recall.domain.model.TaskStatus
import java.util.UUID

fun TaskEntity.toDomain(): Task = Task(
    id = runCatching { UUID.fromString(id) }.getOrElse { UUID.randomUUID() },
    title = title,
    description = description,
    category = TaskCategory.fromStorageValue(category),
    priority = TaskPriority.fromStorageValue(priority),
    status = TaskStatus.fromStorageValue(status),
    dueAtEpochMs = dueAt,
    scheduledAtEpochMs = scheduledAt,
    createdAtEpochMs = createdAt,
    updatedAtEpochMs = updatedAt,
    completedAtEpochMs = completedAt,
    isDeleted = isDeleted
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id.toString(),
    title = title.trim(),
    description = description.trim(),
    category = category.name,
    priority = priority.name,
    status = status.name,
    dueAt = dueAtEpochMs,
    scheduledAt = scheduledAtEpochMs,
    createdAt = createdAtEpochMs,
    updatedAt = updatedAtEpochMs,
    completedAt = completedAtEpochMs,
    isDeleted = isDeleted
)
