package com.sahilos.recall.core.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.sahilos.recall.core.common.ClockProvider
import com.sahilos.recall.domain.model.Task
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.UUID
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clockProvider: ClockProvider
) {
    fun syncReminderFor(task: Task) {
        val workName = workNameFor(task.id)
        val workManager = WorkManager.getInstance(context)
        val triggerAt = task.scheduledAtEpochMs ?: task.dueAtEpochMs
        if (task.isDeleted || task.status.isTerminal || triggerAt == null) {
            workManager.cancelUniqueWork(workName)
            return
        }
        val delayMs = triggerAt - clockProvider.nowEpochMs()
        if (delayMs <= 0L) {
            workManager.cancelUniqueWork(workName)
            return
        }
        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
            .setInputData(
                workDataOf(
                    TaskReminderWorker.KEY_TASK_ID to task.id.toString(),
                    TaskReminderWorker.KEY_TITLE to task.title,
                    TaskReminderWorker.KEY_BODY to "${task.category.displayName} • ${task.priority.displayName}"
                )
            )
            .build()
        workManager.enqueueUniqueWork(workName, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancelReminder(taskId: UUID) {
        WorkManager.getInstance(context).cancelUniqueWork(workNameFor(taskId))
    }

    private fun workNameFor(id: UUID): String = "task_reminder_$id"
}
