package com.sahilos.recall.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.sahilos.recall.core.datastore.BackupPreferences
import com.sahilos.recall.domain.repository.BackupRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltWorker
class BackupWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repo: BackupRepository,
    private val prefs: BackupPreferences
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        return try {
            val bytes = repo.createBackup(null)
            val dir = File(applicationContext.filesDir, "auto_backups").apply { mkdirs() }
            val fileName = "recall-backup-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".recallbackup"
            val file = File(dir, fileName)
            file.writeBytes(bytes)
            // Keep last 5 only
            val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
            files.drop(5).forEach { it.delete() }
            prefs.setLastSuccess(fileName, file.absolutePath, System.currentTimeMillis())
            Result.success()
        } catch (e: Exception) {
            Result.failure() // was retry() - retry caused phantom re-runs on any error
        }
    }
}
