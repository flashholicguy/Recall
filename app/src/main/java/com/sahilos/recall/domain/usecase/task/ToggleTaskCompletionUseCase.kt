package com.sahilos.recall.domain.usecase.task

import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.domain.repository.TaskRepository
import javax.inject.Inject

class ToggleTaskCompletionUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider
) {
    suspend operator fun invoke(task: Task): AppResult<Unit> {
        val targetStatus = if (task.status == TaskStatus.DONE) {
            TaskStatus.NOT_STARTED
        } else {
            TaskStatus.DONE
        }
        return taskRepository.setTaskStatus(
            id = task.id,
            status = targetStatus,
            actionTimestampEpochMs = clockProvider.nowEpochMs()
        )
    }
}
