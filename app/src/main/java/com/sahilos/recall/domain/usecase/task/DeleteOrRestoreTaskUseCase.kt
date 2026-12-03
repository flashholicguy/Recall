package com.sahilos.recall.domain.usecase.task

import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.repository.TaskRepository
import java.util.UUID
import javax.inject.Inject

class DeleteOrRestoreTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider
) {
    suspend fun softDelete(id: UUID): AppResult<Unit> =
        taskRepository.softDeleteTask(
            id = id,
            deletedAtEpochMs = clockProvider.nowEpochMs()
        )

    suspend fun restore(id: UUID): AppResult<Unit> =
        taskRepository.restoreTask(
            id = id,
            restoredAtEpochMs = clockProvider.nowEpochMs()
        )
}
