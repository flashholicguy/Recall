package com.sahilos.recall

import com.sahilos.recall.data.local.entity.TaskEntity
import com.sahilos.recall.data.mapper.toDomain
import com.sahilos.recall.data.mapper.toEntity
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.domain.model.TaskPriority
import com.sahilos.recall.domain.model.TaskStatus
import java.util.UUID
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskMapperTest {

    @Test
    fun `round trip between Task domain model and TaskEntity preserves fields`() {
        val id = UUID.fromString("11111111-1111-1111-1111-111111111111")
        val task = Task(
            id = id,
            title = "  Verify ODU signal alignment  ",
            description = "  Check SNR and RSRP values  ",
            category = TaskCategory.WORK,
            priority = TaskPriority.HIGH,
            status = TaskStatus.IN_PROGRESS,
            dueAtEpochMs = 1_765_000_000_000L,
            scheduledAtEpochMs = 1_764_990_000_000L,
            createdAtEpochMs = 1_764_900_000_000L,
            updatedAtEpochMs = 1_764_950_000_000L,
            completedAtEpochMs = null,
            isDeleted = false
        )

        val entity = task.toEntity()
        val roundTripped = entity.toDomain()

        assertEquals(id.toString(), entity.id)
        assertEquals("Verify ODU signal alignment", entity.title)
        assertEquals("Check SNR and RSRP values", entity.description)
        assertEquals(roundTripped.id, task.id)
        assertEquals(roundTripped.category, TaskCategory.WORK)
        assertEquals(roundTripped.priority, TaskPriority.HIGH)
        assertEquals(roundTripped.status, TaskStatus.IN_PROGRESS)
        assertEquals(roundTripped.dueAtEpochMs, 1_765_000_000_000L)
    }

    @Test
    fun `unknown enum strings map safely to fallback values`() {
        val entity = TaskEntity(
            id = UUID.randomUUID().toString(),
            title = "Fallback test",
            description = "",
            category = "UNKNOWN_CAT",
            priority = "UNKNOWN_PRIO",
            status = "UNKNOWN_STATUS",
            dueAt = null,
            scheduledAt = null,
            createdAt = 100L,
            updatedAt = 200L,
            completedAt = null,
            isDeleted = false
        )

        val domain = entity.toDomain()
        assertEquals(TaskCategory.PERSONAL, domain.category)
        assertEquals(TaskPriority.NORMAL, domain.priority)
        assertEquals(TaskStatus.INBOX, domain.status)
    }
}
