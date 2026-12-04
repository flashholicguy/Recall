package com.sahilos.recall.feature.tasks
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahilos.recall.core.common.AppResult
import com.sahilos.recall.core.common.ClockProvider
import java.time.LocalDate
import java.time.ZoneId
import com.sahilos.recall.core.notifications.TaskReminderScheduler
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskCategory
import com.sahilos.recall.domain.model.TaskFilter
import com.sahilos.recall.domain.model.TaskPriority
import com.sahilos.recall.domain.model.TaskSort
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.domain.usecase.task.DeleteTaskUseCase
import com.sahilos.recall.domain.usecase.task.ObserveTasksUseCase
import com.sahilos.recall.domain.usecase.task.RestoreTaskUseCase
import com.sahilos.recall.domain.usecase.task.SetTaskStatusUseCase
import com.sahilos.recall.domain.repository.TaskRepository
import com.sahilos.recall.domain.usecase.task.UpsertTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class TasksViewModel @Inject constructor(
    private val observeTasksUseCase: ObserveTasksUseCase,
    private val upsertTaskUseCase: UpsertTaskUseCase,
    private val setTaskStatusUseCase: SetTaskStatusUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val restoreTaskUseCase: RestoreTaskUseCase,
    private val taskRepository: TaskRepository,
    private val reminderScheduler: TaskReminderScheduler,
    private val clockProvider: ClockProvider
) : ViewModel() {
    private val filterFlow = MutableStateFlow<TaskFilter>(TaskFilter.All)
    private val sortFlow = MutableStateFlow(TaskSort.DUE_DATE_ASC)
    private val searchFlow = MutableStateFlow("")
    private val editorDraftFlow = MutableStateFlow<TaskEditorDraft?>(null)
    private val deletedTaskStackFlow = MutableStateFlow<List<UUID>>(emptyList())
    private val bannerMessageFlow = MutableStateFlow<String?>(null)
    private val isTrashOpenFlow = MutableStateFlow(false)
    private val statusBeforeDone = mutableMapOf<UUID, TaskStatus>()
    fun clockZoneId(): ZoneId = clockProvider.zoneId()
    fun today(): LocalDate = LocalDate.now(clockProvider.zoneId())
    private val queryStream = combine(
        filterFlow,
        sortFlow,
        searchFlow.debounce(150L).distinctUntilChanged()
    ) { filter, sort, query ->
        Triple(filter, sort, query)
    }.flatMapLatest { (filter, sort, query) ->
        observeTasksUseCase(filter = filter, sort = sort, searchQuery = query)
    }
    val uiState: StateFlow<TasksUiState> = combine(
        queryStream,
        filterFlow,
        sortFlow,
        searchFlow,
        editorDraftFlow,
        deletedTaskStackFlow,
        bannerMessageFlow,
        taskRepository.observeDeletedTasks(),
        isTrashOpenFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tasks = values[0] as List<Task>
        val filter = values[1] as TaskFilter
        val sort = values[2] as TaskSort
        val query = values[3] as String
        val draft = values[4] as TaskEditorDraft?
        val deletedStack = values[5] as List<UUID>
        val deletedId = deletedStack.lastOrNull()
        val banner = values[6] as String?
        @Suppress("UNCHECKED_CAST")
        val deletedTasks = values[7] as List<Task>
        val isTrashOpen = values[8] as Boolean
        TasksUiState(
            tasks = tasks,
            selectedFilter = filter,
            selectedSort = sort,
            searchQuery = query,
            isLoading = false,
            editorDraft = draft,
            lastDeletedTaskId = deletedId,
            bannerMessage = banner,
            deletedTasks = deletedTasks,
            isTrashOpen = isTrashOpen
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = TasksUiState()
    )
    fun onSelectFilter(filter: TaskFilter) {
        filterFlow.value = filter
    }
    fun onSelectSort(sort: TaskSort) {
        sortFlow.value = sort
    }
    fun onSearchQueryChanged(query: String) {
        searchFlow.value = query
    }
    fun onOpenCreateTask(defaultCategory: TaskCategory = TaskCategory.PERSONAL) {
        editorDraftFlow.value = TaskEditorDraft(
            category = if (filterFlow.value is TaskFilter.ByCategory) {
                (filterFlow.value as TaskFilter.ByCategory).category
            } else {
                defaultCategory
            }
        )
    }
    fun onOpenEditTask(task: Task) {
        editorDraftFlow.value = TaskEditorDraft(
            id = task.id,
            title = task.title,
            description = task.description,
            category = task.category,
            priority = task.priority,
            status = task.status,
            dueAtEpochMs = task.dueAtEpochMs,
            scheduledAtEpochMs = task.scheduledAtEpochMs,
            createdAtEpochMs = task.createdAtEpochMs,
            completedAtEpochMs = task.completedAtEpochMs
        )
    }
    fun onDismissEditor() {
        editorDraftFlow.value = null
    }
    fun onDraftTitleChanged(title: String) {
        editorDraftFlow.update { it?.copy(title = title, errorMessage = null) }
    }
    fun onDraftDescriptionChanged(description: String) {
        editorDraftFlow.update { it?.copy(description = description) }
    }
    fun onDraftCategoryChanged(category: TaskCategory) {
        editorDraftFlow.update { it?.copy(category = category) }
    }
    fun onDraftPriorityChanged(priority: TaskPriority) {
        editorDraftFlow.update { it?.copy(priority = priority) }
    }
    fun onDraftStatusChanged(status: TaskStatus) {
        editorDraftFlow.update { it?.copy(status = status) }
    }
    fun onDraftDueAtChanged(dueAtEpochMs: Long?) {
        editorDraftFlow.update { it?.copy(dueAtEpochMs = dueAtEpochMs) }
    }
    fun onDraftScheduledAtChanged(scheduledAtEpochMs: Long?) {
        editorDraftFlow.update { it?.copy(scheduledAtEpochMs = scheduledAtEpochMs) }
    }
    fun onSaveTask() {
        val draft = editorDraftFlow.value ?: return
        viewModelScope.launch {
            val taskToSave = Task(
                id = draft.id ?: UUID.randomUUID(),
                title = draft.title,
                description = draft.description,
                category = draft.category,
                priority = draft.priority,
                status = draft.status,
                dueAtEpochMs = draft.dueAtEpochMs,
                scheduledAtEpochMs = draft.scheduledAtEpochMs,
                createdAtEpochMs = draft.createdAtEpochMs ?: 0L,
                updatedAtEpochMs = 0L,
                completedAtEpochMs = draft.completedAtEpochMs
            )
            when (val result = upsertTaskUseCase(taskToSave)) {
                is AppResult.Success -> {
                    reminderScheduler.syncReminderFor(taskToSave)
                    editorDraftFlow.value = null
                }
                is AppResult.Error -> {
                    editorDraftFlow.update { it?.copy(errorMessage = result.message) }
                }
            }
        }
    }
    fun onToggleTaskCompleted(task: Task) {
        val nextStatus = if (task.status == TaskStatus.DONE) {
            statusBeforeDone.remove(task.id) ?: TaskStatus.NOT_STARTED
        } else {
            statusBeforeDone[task.id] = task.status
            TaskStatus.DONE
        }
        onChangeTaskStatus(task.id, nextStatus, taskForReminder = task.copy(status = nextStatus))
    }
    fun onChangeTaskStatus(taskId: UUID, status: TaskStatus, taskForReminder: Task? = null) {
        viewModelScope.launch {
            when (val result = setTaskStatusUseCase(taskId, status)) {
                is AppResult.Success -> {
                    if (status == TaskStatus.DONE || status == TaskStatus.CANCELLED) {
                        reminderScheduler.cancelReminder(taskId)
                    } else if (taskForReminder != null) {
                        reminderScheduler.syncReminderFor(taskForReminder)
                    }
                }
                is AppResult.Error -> bannerMessageFlow.value = result.message
            }
        }
    }
    fun onDeleteTask(taskId: UUID) {
        viewModelScope.launch {
            when (val result = deleteTaskUseCase(taskId)) {
                is AppResult.Success -> {
                    reminderScheduler.cancelReminder(taskId)
                    deletedTaskStackFlow.update { it + taskId }
                    bannerMessageFlow.value = "Task moved to trash."
                }
                is AppResult.Error -> bannerMessageFlow.value = result.message
            }
        }
    }
    fun onUndoDelete() {
        val deletedId = deletedTaskStackFlow.value.lastOrNull() ?: return
        viewModelScope.launch {
            when (val result = restoreTaskUseCase(deletedId)) {
                is AppResult.Success -> {
                    deletedTaskStackFlow.update { it.dropLast(1) }
                    // Chain: if more deletes are stacked, offer Undo for the next one
                    bannerMessageFlow.value =
                        if (deletedTaskStackFlow.value.isNotEmpty()) "Task moved to trash." else null
                }
                is AppResult.Error -> bannerMessageFlow.value = result.message
            }
        }
    }
    fun onConsumeBanner() {
        bannerMessageFlow.value = null
        // Do NOT clear deletedTaskStackFlow here: dismissing one snackbar
        // must not destroy Undo for earlier deletes still in the stack.
    }
    fun onOpenTrash() { isTrashOpenFlow.value = true }
    fun onDismissTrash() { isTrashOpenFlow.value = false }
    fun onRestoreFromTrash(taskId: UUID) {
        viewModelScope.launch {
            when (val r = restoreTaskUseCase(taskId)) {
                is AppResult.Success -> {
                    deletedTaskStackFlow.update { it.filterNot { id -> id == taskId } }
                    bannerMessageFlow.value = "Task restored."
                }
                is AppResult.Error -> bannerMessageFlow.value = r.message
            }
        }
    }
    fun onDeleteTaskPermanently(taskId: UUID) {
        viewModelScope.launch {
            when (val r = taskRepository.deleteTaskPermanently(taskId)) {
                is AppResult.Success -> {
                    deletedTaskStackFlow.update { it.filterNot { id -> id == taskId } }
                    bannerMessageFlow.value = "Deleted permanently."
                }
                is AppResult.Error -> bannerMessageFlow.value = r.message
            }
        }
    }
    fun onEmptyTaskTrash() {
        viewModelScope.launch {
            when (val r = taskRepository.emptyTaskTrash()) {
                is AppResult.Success -> {
                    deletedTaskStackFlow.value = emptyList()
                    bannerMessageFlow.value = "Trash emptied."
                }
                is AppResult.Error -> bannerMessageFlow.value = r.message
            }
        }
    }
}
