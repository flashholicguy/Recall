package com.sahilos.recall.data.repository
import android.content.Context
import com.sahilos.recall.core.datastore.BackupPreferences
import com.sahilos.recall.data.local.backup.BackupFileManager
import com.sahilos.recall.data.local.backup.PreferencesBackupDto
import com.sahilos.recall.data.local.backup.toBackupDto
import com.sahilos.recall.data.local.backup.toEntity
import com.sahilos.recall.data.local.dao.IdeaDao
import com.sahilos.recall.data.local.dao.TaskDao
import com.sahilos.recall.domain.model.BackupInfo
import com.sahilos.recall.domain.repository.BackupRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton
@Singleton
class BackupRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskDao: TaskDao,
    private val ideaDao: IdeaDao,
    private val fileManager: BackupFileManager,
    private val prefs: BackupPreferences
) : BackupRepository {
    override suspend fun createBackup(password: String?): ByteArray {
        val tasks = taskDao.getAllTasksSync().map { it.toBackupDto() }
        val ideas = ideaDao.getAllIdeasSync().map { it.toBackupDto() }
        val s = prefs.settings.first()
        val pDto = PreferencesBackupDto(s.enabled, s.destination, s.autoEnabled, s.autoInterval, s.reminderEnabled, s.reminderIntervalDays, s.keepCount)
        val version = try { context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0" } catch (e: Exception) { "1.0" }
        return fileManager.buildZip(tasks, ideas, pDto, version, password)
    }
    override suspend fun restoreBackup(bytes: ByteArray, password: String?): Result<BackupInfo> {
        return try {
            val (tasks, ideas, manifest) = fileManager.readZip(bytes, password)
            taskDao.deleteAllTasks()
            taskDao.insertAllTasks(tasks.map { it.toEntity() })
            ideaDao.deleteAllIdeas()
            ideaDao.insertAllIdeas(ideas.map { it.toEntity() })
            Result.success(BackupInfo(manifest.checksum + ".recallbackup", "", System.currentTimeMillis(), tasks.size, ideas.size, manifest.isEncrypted, bytes.size.toLong(), true))
        } catch (e: Exception) { Result.failure(e) }
    }
    override suspend fun verifyBackup(bytes: ByteArray, password: String?): Boolean {
        return try { fileManager.readZip(bytes, password); true } catch (e: Exception) { false }
    }
    override suspend fun getLastBackup(): BackupInfo? {
        val s = prefs.settings.first()
        if (s.lastFileName.isEmpty()) return null
        return BackupInfo(s.lastFileName, s.lastFileUri, s.lastSuccessAt, 0, 0, s.encryptionEnabled, 0L, true)
    }
}
