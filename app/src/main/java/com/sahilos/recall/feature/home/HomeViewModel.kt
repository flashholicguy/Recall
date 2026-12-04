package com.sahilos.recall.feature.home
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahilos.recall.core.notifications.TaskReminderScheduler
import com.sahilos.recall.domain.model.DashboardSummary
import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskStatus
import com.sahilos.recall.domain.repository.TaskRepository
import com.sahilos.recall.domain.usecase.task.SetTaskStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
@HiltViewModel
class HomeViewModel @Inject constructor(
    taskRepository: TaskRepository,
    private val setTaskStatusUseCase: SetTaskStatusUseCase,
    private val reminderScheduler: TaskReminderScheduler
) : ViewModel() {
    private val statusBeforeDone = mutableMapOf<java.util.UUID, TaskStatus>()
    val summary: StateFlow<DashboardSummary> = taskRepository.observeDashboardSummary()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = DashboardSummary()
        )
    fun onToggleTaskDone(task: Task) {
        viewModelScope.launch {
            val nextStatus = if (task.status == TaskStatus.DONE) {
                statusBeforeDone.remove(task.id) ?: TaskStatus.NOT_STARTED
            } else {
                statusBeforeDone[task.id] = task.status
                TaskStatus.DONE
            }
            when (val result = setTaskStatusUseCase(task.id, nextStatus)) {
                is com.sahilos.recall.core.common.AppResult.Success -> {
                    if (nextStatus == TaskStatus.DONE) {
                        reminderScheduler.cancelReminder(task.id)
                    } else {
                        reminderScheduler.syncReminderFor(task.copy(status = nextStatus))
                    }
                }
                is com.sahilos.recall.core.common.AppResult.Error -> Unit
            }
        }
    }
}
