package com.sahilos.recall.domain.usecase.backup

import android.content.Context
import com.sahilos.recall.domain.model.AutoBackupFile
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

class ListAutoBackupsUseCase @Inject constructor(
    @ApplicationContext private val context: Context
) {
    operator fun invoke(): List<AutoBackupFile> {
        val dir = File(context.filesDir, "auto_backups")
        if (!dir.exists()) return emptyList()
        return (dir.listFiles() ?: emptyArray())
            .filter { it.isFile && it.name.endsWith(".recallbackup") }
            .sortedByDescending { it.lastModified() }
            .map { AutoBackupFile(it.name, it.absolutePath, it.length(), it.lastModified()) }
    }
}
