package com.sahilos.recall.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahilos.recall.domain.repository.BackupRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repo: BackupRepository
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            repo.createBackup(null)
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
