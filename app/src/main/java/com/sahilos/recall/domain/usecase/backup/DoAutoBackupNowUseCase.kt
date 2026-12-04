package com.sahilos.recall.domain.usecase.backup

import android.content.Context
import com.sahilos.recall.core.datastore.BackupPreferences
import com.sahilos.recall.domain.repository.BackupRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

class DoAutoBackupNowUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repo: BackupRepository,
    private val prefs: BackupPreferences
) {
    suspend operator fun invoke(): String {
        val bytes = repo.createBackup(null)
        val dir = File(context.filesDir, "auto_backups").apply { mkdirs() }
        val fileName = "recall-backup-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date()) + ".recallbackup"
        val file = File(dir, fileName)
        file.writeBytes(bytes)
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(5)?.forEach { it.delete() }
        prefs.setLastSuccess(fileName, file.absolutePath, System.currentTimeMillis())
        return fileName
    }
}
