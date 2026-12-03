package com.sahilos.recall.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {
    const val TASK_REMINDERS_ID = "recall_task_reminders"
    const val BACKUP_STATUS_ID = "recall_backup_status"

    fun registerAll(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        val reminders = NotificationChannel(
            TASK_REMINDERS_ID,
            "Task Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders for scheduled and due tasks"
        }

        val backups = NotificationChannel(
            BACKUP_STATUS_ID,
            "Backup Status",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Backup Guardian progress and completion alerts"
        }

        manager.createNotificationChannels(listOf(reminders, backups))
    }
}
