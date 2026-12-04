package com.sahilos.recall

import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.feature.tasks.TaskEditorDraft
import org.junit.Assert.assertEquals
import org.junit.Test

class CreationDefaultsTest {

    @Test
    fun `new manual task defaults to PERSONAL`() {
        val task = Task(
            title = "Test",
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 100L
        )
        assertEquals(TaskCategory.PERSONAL, task.category)
    }

    @Test
    fun `new editor draft defaults to PERSONAL`() {
        val draft = TaskEditorDraft()
        assertEquals(TaskCategory.PERSONAL, draft.category)
    }

    @Test
    fun `explicit category is not overridden by default`() {
        val task = Task(
            title = "Test",
            category = TaskCategory.WORK,
            createdAtEpochMs = 100L,
            updatedAtEpochMs = 100L
        )
        assertEquals(TaskCategory.WORK, task.category)
    }
}
