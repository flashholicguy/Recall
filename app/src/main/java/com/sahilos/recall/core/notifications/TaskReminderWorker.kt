package com.sahilos.recall.core.notifications
import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.repository.TaskRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.UUID
@HiltWorker
class TaskReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val notificationManager: RecallNotificationManager,
    private val taskRepository: TaskRepository,
    private val clockProvider: ClockProvider
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val taskIdStr = inputData.getString(KEY_TASK_ID) ?: return Result.failure()
        val taskId = runCatching { UUID.fromString(taskIdStr) }.getOrNull()
            ?: return Result.failure()
        // Re-check DB: task may have been completed / cancelled / deleted
        // after this work was scheduled (e.g. toggled from Tasks screen).
        val task = taskRepository.observeTaskById(taskId).first()
            ?: return Result.success() // gone / purged: nothing to remind
        if (task.isDeleted || task.status.isTerminal) return Result.success()
        // If it was rescheduled to the future, don't fire the stale reminder.
        // The new syncReminderFor() call will have enqueued fresh work.
        val triggerAt = task.scheduledAtEpochMs ?: task.dueAtEpochMs
        // Grace window: worker may fire up to 60s late, don't re-fire a reminder that far in the future.
        val reminderGraceWindowMs = 60_000L
        if (triggerAt != null && triggerAt > clockProvider.nowEpochMs() + reminderGraceWindowMs) {
            return Result.success()
        }
        notificationManager.showTaskReminder(
            notificationId = taskId.hashCode(),
            title = task.title,
            body = "${task.category.displayName} • ${task.priority.displayName}"
        )
        return Result.success()
    }
    companion object {
        const val KEY_TASK_ID = "task_id"
        const val KEY_TITLE = "title"
        const val KEY_BODY = "body"
    }
}
