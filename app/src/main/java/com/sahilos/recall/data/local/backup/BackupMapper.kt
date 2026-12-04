package com.sahilos.recall.data.local.backup
import com.sahilos.recall.data.local.entity.IdeaEntity
import com.sahilos.recall.data.local.entity.TaskEntity
fun TaskEntity.toBackupDto() = TaskBackupDto(id, title, description, category, priority, status, dueAt, scheduledAt, createdAt, updatedAt, completedAt, isDeleted)
fun TaskBackupDto.toEntity() = TaskEntity(id, title, description, category, priority, status, dueAt, scheduledAt, createdAt, updatedAt, completedAt, isDeleted)
fun IdeaEntity.toBackupDto() = IdeaBackupDto(id, text, createdAt, isPinned)
fun IdeaBackupDto.toEntity() = IdeaEntity(id, text, createdAt, isPinned)
