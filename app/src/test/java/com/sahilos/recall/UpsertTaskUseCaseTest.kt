package com.sahilos.recall
import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.model.DashboardSummary
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskFilter
import com.sahilos.recall.domain.model.TaskSort
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.domain.repository.TaskRepository
import com.sahilos.recall.domain.usecase.task.UpsertTaskUseCase
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
class UpsertTaskUseCaseTest {
    private class FakeTaskRepository : TaskRepository {
        val saved = MutableStateFlow<List<Task>>(emptyList())
        override fun observeTasks(
            filter: TaskFilter,
            sort: TaskSort,
            searchQuery: String
        ): Flow<List<Task>> = saved
        override fun observeTaskById(id: UUID): Flow<Task?> =
            MutableStateFlow(saved.value.firstOrNull { it.id == id })
        override fun observeDashboardSummary(): Flow<DashboardSummary> =
            MutableStateFlow(DashboardSummary())
        override suspend fun upsertTask(task: Task): AppResult<Unit> {
            saved.value = saved.value.filterNot { it.id == task.id } + task
            return AppResult.Success(Unit)
        }
        override suspend fun setTaskStatus(
            id: UUID,
            status: TaskStatus,
            actionTimestampEpochMs: Long
        ): AppResult<Unit> = AppResult.Success(Unit)
        override suspend fun softDeleteTask(id: UUID, deletedAtEpochMs: Long): AppResult<Unit> =
            AppResult.Success(Unit)
        override suspend fun restoreTask(id: UUID, restoredAtEpochMs: Long): AppResult<Unit> =
            AppResult.Success(Unit)
        override suspend fun purgeDeletedBefore(cutoffEpochMs: Long): AppResult<Int> =
            AppResult.Success(0)
        override fun observeDeletedTasks(): Flow<List<Task>> =
            MutableStateFlow(emptyList())
        override suspend fun deleteTaskPermanently(id: UUID): AppResult<Unit> =
            AppResult.Success(Unit)
        override suspend fun emptyTaskTrash(): AppResult<Int> =
            AppResult.Success(0)
    }
    private val fixedClock = object : ClockProvider {
        override fun nowEpochMs(): Long = 1_764_788_760_000L
        override fun nowInstant(): Instant = Instant.ofEpochMilli(nowEpochMs())
        override fun zoneId(): ZoneId = ZoneOffset.UTC
    }
    @Test
    fun `blank title returns error`() = runTest {
        val repo = FakeTaskRepository()
        val useCase = UpsertTaskUseCase(repo, fixedClock)
        val result = useCase(
            Task(
                title = "   ",
                createdAtEpochMs = 0L,
                updatedAtEpochMs = 0L
            )
        )
        assertTrue(result is AppResult.Error)
        assertTrue(repo.saved.value.isEmpty())
    }
    @Test
    fun `marking task DONE sets completedAtEpochMs and reopening clears it`() = runTest {
        val repo = FakeTaskRepository()
        val useCase = UpsertTaskUseCase(repo, fixedClock)
        val id = UUID.randomUUID()
        val doneResult = useCase(
            Task(
                id = id,
                title = "Test task",
                status = TaskStatus.DONE,
                createdAtEpochMs = 1_000L,
                updatedAtEpochMs = 1_000L
            )
        )
        assertTrue(doneResult is AppResult.Success)
        assertNotNull(repo.saved.value.first().completedAtEpochMs)
        val reopenResult = useCase(
            repo.saved.value.first().copy(status = TaskStatus.IN_PROGRESS)
        )
        assertTrue(reopenResult is AppResult.Success)
        assertNull(repo.saved.value.first().completedAtEpochMs)
    }
}
