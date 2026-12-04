package com.sahilos.recall.domain.usecase.backup

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.sahilos.recall.data.worker.BackupWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Calendar
import java.util.concurrent.TimeUnit
import javax.inject.Inject

class ScheduleBackupUseCase @Inject constructor(@ApplicationContext private val context: Context) {
    suspend operator fun invoke() {
        val now = Calendar.getInstance()
        val next2am = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 2); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
        }
        val delay = next2am.timeInMillis - now.timeInMillis
        val req = PeriodicWorkRequestBuilder<BackupWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "recall_auto_backup",
            ExistingPeriodicWorkPolicy.UPDATE, // UPDATE = replaces old anytime schedule with 2AM schedule
            req
        )
    }
}
