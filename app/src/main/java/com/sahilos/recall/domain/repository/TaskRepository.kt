package com.sahilos.recall.domain.repository
import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.domain.model.DashboardSummary
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskFilter
import com.sahilos.recall.domain.model.TaskSort
import com.sahilos.recall.domain.model.TaskStatus
import java.util.UUID
import kotlinx.coroutines.flow.Flow
interface TaskRepository {
    fun observeTasks(
        filter: TaskFilter = TaskFilter.All,
        sort: TaskSort = TaskSort.DUE_DATE_ASC,
        searchQuery: String = ""
    ): Flow<List<Task>>
    fun observeDeletedTasks(): Flow<List<Task>>
    suspend fun deleteTaskPermanently(id: UUID): AppResult<Unit>
    suspend fun emptyTaskTrash(): AppResult<Int>
    fun observeTaskById(id: UUID): Flow<Task?>
    fun observeDashboardSummary(): Flow<DashboardSummary>
    suspend fun upsertTask(task: Task): AppResult<Unit>
    suspend fun setTaskStatus(
        id: UUID,
        status: TaskStatus,
        actionTimestampEpochMs: Long
    ): AppResult<Unit>
    suspend fun softDeleteTask(
        id: UUID,
        deletedAtEpochMs: Long
    ): AppResult<Unit>
    suspend fun restoreTask(
        id: UUID,
        restoredAtEpochMs: Long
    ): AppResult<Unit>
    suspend fun purgeDeletedBefore(cutoffEpochMs: Long): AppResult<Int>
}
