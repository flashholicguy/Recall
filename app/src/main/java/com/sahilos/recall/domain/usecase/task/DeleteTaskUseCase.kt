package com.sahilos.recall.domain.usecase.task

import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.repository.TaskRepository
import java.util.UUID
import javax.inject.Inject

class DeleteTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider
) {
    suspend operator fun invoke(taskId: UUID): AppResult<Unit> =
        taskRepository.softDeleteTask(
            id = taskId,
            deletedAtEpochMs = clockProvider.nowEpochMs()
        )
}
