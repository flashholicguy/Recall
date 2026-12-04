package com.sahilos.recall.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahilos.recall.domain.usecase.backup.DoAutoBackupNowUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val doAutoBackupNow: DoAutoBackupNowUseCase
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            doAutoBackupNow()
            Result.success()
        } catch (e: Exception) {
            Result.failure()
        }
    }
}
