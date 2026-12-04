package com.sahilos.recall.data.repository
import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.core.common.DispatcherProvider
import com.sahilos.recall.core.common.endOfDayExclusiveEpochMs
import com.sahilos.recall.core.common.startOfDayEpochMs
import com.sahilos.recall.data.local.dao.TaskDao
import com.sahilos.recall.data.mapper.toDomain
import com.sahilos.recall.data.mapper.toEntity
import com.sahilos.recall.domain.model.DashboardSummary
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskFilter
import com.sahilos.recall.domain.model.TaskSort
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.domain.repository.TaskRepository
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val clockProvider: ClockProvider,
    private val dispatchers: DispatcherProvider
) : TaskRepository {
    override fun observeTasks(
        filter: TaskFilter,
        sort: TaskSort,
        searchQuery: String
    ): Flow<List<Task>> = taskDao.observeAllActiveTasks()
        .map { entities ->
            val zoneId = clockProvider.zoneId()
            val today = Instant.ofEpochMilli(clockProvider.nowEpochMs()).atZone(zoneId).toLocalDate()
            val startOfToday = today.startOfDayEpochMs(zoneId)
            val endOfTodayExclusive = today.endOfDayExclusiveEpochMs(zoneId)
            val normalizedQuery = searchQuery.trim().lowercase()
            entities.asSequence()
                .map { it.toDomain() }
                .filter { task -> matchesFilter(task, filter, startOfToday, endOfTodayExclusive) }
                .filter { task -> matchesQuery(task, normalizedQuery) }
                .sortedWith(comparatorFor(sort))
                .toList()
        }
        .flowOn(dispatchers.default)
    override fun observeDeletedTasks(): Flow<List<Task>> =
        taskDao.observeDeletedTasks().map { it.map { e -> e.toDomain() } }.flowOn(dispatchers.io)
    override suspend fun deleteTaskPermanently(id: UUID): AppResult<Unit> = withContext(dispatchers.io) {
        try { taskDao.deleteById(id.toString()); AppResult.Success(Unit) }
        catch (e: Throwable) { AppResult.Error("Failed to permanently delete task.", e) }
    }
    override suspend fun emptyTaskTrash(): AppResult<Int> = withContext(dispatchers.io) {
        try { AppResult.Success(taskDao.deleteAllDeletedTasks()) }
        catch (e: Throwable) { AppResult.Error("Failed to empty trash.", e) }
    }
    override fun observeTaskById(id: UUID): Flow<Task?> =
        taskDao.observeTaskById(id.toString())
            .map { it?.toDomain() }
            .flowOn(dispatchers.io)
    override fun observeDashboardSummary(): Flow<DashboardSummary> =
        taskDao.observeAllActiveTasks()
            .map { entities ->
                val zoneId = clockProvider.zoneId()
                val today = Instant.ofEpochMilli(clockProvider.nowEpochMs()).atZone(zoneId).toLocalDate()
                val startOfToday = today.startOfDayEpochMs(zoneId)
                val endOfTodayExclusive = today.endOfDayExclusiveEpochMs(zoneId)
                val allTasks = entities.map { it.toDomain() }
                val nonTerminal = allTasks.filter { !it.status.isTerminal }
                val overdue = nonTerminal
                    .filter { task ->
                        val due = task.dueAtEpochMs
                        due != null && due < startOfToday
                    }
                    .sortedWith(comparatorFor(TaskSort.DUE_DATE_ASC))
                val overdueIds = overdue.map { it.id }.toSet()
                val todayTasks = nonTerminal
                    .filter { task ->
                        if (task.id in overdueIds) return@filter false
                        val dueToday = task.dueAtEpochMs?.let { it in startOfToday until endOfTodayExclusive } == true
                        val scheduledToday = task.scheduledAtEpochMs?.let { it in startOfToday until endOfTodayExclusive } == true
                        dueToday || scheduledToday
                    }
                    .sortedWith(comparatorFor(TaskSort.SCHEDULED_ASC))
                val upcoming = nonTerminal
                    .filter { task ->
                        if (task.id in overdueIds) return@filter false
                        val dueAfterToday = task.dueAtEpochMs?.let { it >= endOfTodayExclusive } == true
                        val scheduledAfterToday = task.scheduledAtEpochMs?.let { it >= endOfTodayExclusive } == true
                        dueAfterToday || scheduledAfterToday
                    }
                    .sortedWith(comparatorFor(TaskSort.DUE_DATE_ASC))
                val recent = allTasks
                    .sortedByDescending { it.updatedAtEpochMs }
                    .take(5)
                val completedCount = allTasks.count { it.status == TaskStatus.DONE }
                val activeCount = allTasks.count { it.status != TaskStatus.DONE && it.status != TaskStatus.CANCELLED }
                DashboardSummary(
                    overdueTasks = overdue,
                    todayTasks = todayTasks,
                    upcomingTasks = upcoming,
                    recentlyUpdatedTasks = recent,
                    completedCount = completedCount,
                    activeCount = activeCount
                )
            }
            .flowOn(dispatchers.default)
    override suspend fun upsertTask(task: Task): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            if (task.title.isBlank()) {
                return@withContext AppResult.Error("Task title cannot be empty.")
            }
            val now = clockProvider.nowEpochMs()
            val normalized = task.copy(
                title = task.title.trim(),
                description = task.description.trim(),
                updatedAtEpochMs = now,
                completedAtEpochMs = if (task.status == TaskStatus.DONE) {
                    task.completedAtEpochMs ?: now
                } else {
                    null
                }
            )
            taskDao.upsertTask(normalized.toEntity())
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error("Failed to save task.", t)
        }
    }
    override suspend fun setTaskStatus(
        id: UUID,
        status: TaskStatus,
        actionTimestampEpochMs: Long
    ): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            val completedAt = if (status == TaskStatus.DONE) actionTimestampEpochMs else null
            taskDao.updateTaskStatus(
                id = id.toString(),
                status = status.name,
                completedAt = completedAt,
                updatedAt = actionTimestampEpochMs
            )
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error("Failed to update task status.", t)
        }
    }
    override suspend fun softDeleteTask(
        id: UUID,
        deletedAtEpochMs: Long
    ): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            taskDao.softDeleteTask(id = id.toString(), updatedAt = deletedAtEpochMs)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error("Failed to delete task.", t)
        }
    }
    override suspend fun restoreTask(
        id: UUID,
        restoredAtEpochMs: Long
    ): AppResult<Unit> = withContext(dispatchers.io) {
        try {
            taskDao.restoreTask(id = id.toString(), updatedAt = restoredAtEpochMs)
            AppResult.Success(Unit)
        } catch (t: Throwable) {
            AppResult.Error("Failed to restore task.", t)
        }
    }
    override suspend fun purgeDeletedBefore(cutoffEpochMs: Long): AppResult<Int> =
        withContext(dispatchers.io) {
            try {
                val count = taskDao.deleteSoftDeletedBefore(cutoffEpochMs)
                AppResult.Success(count)
            } catch (t: Throwable) {
                AppResult.Error("Failed to purge deleted tasks.", t)
            }
        }
    private fun matchesFilter(
        task: Task,
        filter: TaskFilter,
        startOfToday: Long,
        endOfTodayExclusive: Long
    ): Boolean = when (filter) {
        TaskFilter.All -> !task.status.isTerminal
        TaskFilter.Inbox -> task.status == TaskStatus.INBOX
        TaskFilter.Completed -> task.status == TaskStatus.DONE
        TaskFilter.Cancelled -> task.status == TaskStatus.CANCELLED
        TaskFilter.Overdue -> !task.status.isTerminal && (task.dueAtEpochMs?.let { it < startOfToday } == true)
        TaskFilter.Today -> !task.status.isTerminal && (
            (task.dueAtEpochMs?.let { it in startOfToday until endOfTodayExclusive } == true) ||
                (task.scheduledAtEpochMs?.let { it in startOfToday until endOfTodayExclusive } == true)
            )
        TaskFilter.Upcoming -> !task.status.isTerminal && (
            (task.dueAtEpochMs?.let { it >= endOfTodayExclusive } == true) ||
                (task.scheduledAtEpochMs?.let { it >= endOfTodayExclusive } == true)
            )
        is TaskFilter.ByCategory -> !task.status.isTerminal && task.category == filter.category
    }
    private fun matchesQuery(task: Task, query: String): Boolean {
        if (query.isEmpty()) return true
        return task.title.lowercase().contains(query) ||
            task.description.lowercase().contains(query) ||
            task.category.displayName.lowercase().contains(query)
    }
    private fun comparatorFor(sort: TaskSort): Comparator<Task> = when (sort) {
        TaskSort.DUE_DATE_ASC -> compareBy<Task>(
            { it.dueAtEpochMs == null },
            { it.dueAtEpochMs ?: Long.MAX_VALUE },
            { -it.priority.rank },
            { it.createdAtEpochMs }
        )
        TaskSort.SCHEDULED_ASC -> compareBy<Task>(
            { it.scheduledAtEpochMs == null },
            { it.scheduledAtEpochMs ?: Long.MAX_VALUE },
            { -it.priority.rank }
        )
        TaskSort.PRIORITY_DESC -> compareBy<Task>(
            { -it.priority.rank },
            { it.dueAtEpochMs ?: Long.MAX_VALUE },
            { it.createdAtEpochMs }
        )
        TaskSort.CREATED_DESC -> compareByDescending<Task> { it.createdAtEpochMs }
        TaskSort.UPDATED_DESC -> compareByDescending<Task> { it.updatedAtEpochMs }
    }
}
