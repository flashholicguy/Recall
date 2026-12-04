package com.sahilos.recall.domain.usecase.backup

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.sahilos.recall.data.worker.BackupWorker
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class RunAutoBackupNowUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke() {
        val req = OneTimeWorkRequestBuilder<BackupWorker>().build()
        WorkManager.getInstance(context).enqueue(req)
    }
}
