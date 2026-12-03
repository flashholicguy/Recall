package com.sahilos.recall.domain.usecase.task

import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.domain.repository.TaskRepository
import javax.inject.Inject

class UpsertTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider
) {
    suspend operator fun invoke(task: Task): AppResult<Unit> {
        val trimmedTitle = task.title.trim()
        if (trimmedTitle.isEmpty()) {
            return AppResult.Error("Task title is required.")
        }
        val now = clockProvider.nowEpochMs()
        val completedAt = when {
            task.status == TaskStatus.DONE -> task.completedAtEpochMs ?: now
            else -> null
        }
        val prepared = task.copy(
            title = trimmedTitle,
            description = task.description.trim(),
            createdAtEpochMs = if (task.createdAtEpochMs == 0L) now else task.createdAtEpochMs,
            updatedAtEpochMs = now,
            completedAtEpochMs = completedAt
        )
        return taskRepository.upsertTask(prepared)
    }
}
