package com.sahilos.recall.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "tasks",
    indices = [
        Index(name = "idx_tasks_active_status", value = ["is_deleted", "status"]),
        Index(name = "idx_tasks_active_due", value = ["is_deleted", "due_at"]),
        Index(name = "idx_tasks_active_scheduled", value = ["is_deleted", "scheduled_at"]),
        Index(name = "idx_tasks_active_category", value = ["is_deleted", "category"])
    ]
)
data class TaskEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "description")
    val description: String,

    @ColumnInfo(name = "category")
    val category: String,

    @ColumnInfo(name = "priority")
    val priority: String,

    @ColumnInfo(name = "status")
    val status: String,

    @ColumnInfo(name = "due_at")
    val dueAt: Long?,

    @ColumnInfo(name = "scheduled_at")
    val scheduledAt: Long?,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,

    @ColumnInfo(name = "completed_at")
    val completedAt: Long?,

    @ColumnInfo(name = "is_deleted")
    val isDeleted: Boolean
)
