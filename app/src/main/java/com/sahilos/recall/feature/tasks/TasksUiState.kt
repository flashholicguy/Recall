package com.sahilos.recall.feature.tasks
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.domain.model.TaskFilter
import com.sahilos.recall.domain.model.TaskPriority
import com.sahilos.recall.domain.model.TaskSort
import com.sahilos.recall.domain.model.TaskStatus
import java.util.UUID
data class TaskEditorDraft(
    val id: UUID? = null,
    val title: String = "",
    val description: String = "",
    val category: TaskCategory = TaskCategory.PERSONAL,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val status: TaskStatus = TaskStatus.INBOX,
    val dueAtEpochMs: Long? = null,
    val scheduledAtEpochMs: Long? = null,
    val createdAtEpochMs: Long? = null,
    val completedAtEpochMs: Long? = null,
    val errorMessage: String? = null
)
data class TasksUiState(
    val tasks: List<Task> = emptyList(),
    val selectedFilter: TaskFilter = TaskFilter.All,
    val selectedSort: TaskSort = TaskSort.DUE_DATE_ASC,
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val editorDraft: TaskEditorDraft? = null,
    val lastDeletedTaskId: UUID? = null,
    val bannerMessage: String? = null,
    val deletedTasks: List<Task> = emptyList(),
    val isTrashOpen: Boolean = false
)
