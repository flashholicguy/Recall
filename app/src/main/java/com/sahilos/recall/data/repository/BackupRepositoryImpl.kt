package com.sahilos.recall.data.repository

import androidx.room.withTransaction
import com.sahilos.recall.core.database.RecallDatabase
import com.sahilos.recall.core.datastore.BackupPreferences
import com.sahilos.recall.data.local.backup.BackupManifestDto
import com.sahilos.recall.data.local.backup.IdeaBackupDto
import com.sahilos.recall.data.local.backup.PreferencesBackupDto
import com.sahilos.recall.data.local.backup.TaskBackupDto
import com.sahilos.recall.data.local.backup.toBackupDto
import com.sahilos.recall.data.local.backup.toEntity
import com.sahilos.recall.domain.model.BackupInfo
import com.sahilos.recall.domain.repository.BackupRepository
import kotlinx.coroutines.flow.first
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    private val db: RecallDatabase,
    private val prefs: BackupPreferences
) : BackupRepository {

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = false }

    override suspend fun createBackup(password: String?): ByteArray {
        // REAL DATA - not "[]"
        val tasks = db.taskDao().getAllTasksSync().map { it.toBackupDto() }
        val ideas = db.ideaDao().getAllIdeasSync().map { it.toBackupDto() }
        val prefsDto = PreferencesBackupDto(
            backupEnabled = true,
            backupDestination = "local",
            backupAutoEnabled = false,
            backupAutoInterval = "weekly",
            backupReminderEnabled = false,
            backupReminderIntervalDays = 7,
            backupKeepCount = 5
        )
        val tasksJson = json.encodeToString(ListSerializer(TaskBackupDto.serializer()), tasks)
        val ideasJson = json.encodeToString(ListSerializer(IdeaBackupDto.serializer()), ideas)
        val prefsJson = json.encodeToString(PreferencesBackupDto.serializer(), prefsDto)
        val checksum = sha256(tasksJson + ideasJson + prefsJson)

        val fileName = "recall-backup-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".recallbackup"
        val manifest = BackupManifestDto(
            backupVersion = 1,
            appVersion = "1.0",
            createdAtIso = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(Date()),
            taskCount = tasks.size,
            ideaCount = ideas.size,
            isEncrypted = password != null,
            encryption = "none",
            checksum = checksum
        )
        val manifestJson = json.encodeToString(BackupManifestDto.serializer(), manifest)

        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json")); zip.write(manifestJson.toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("tasks.json")); zip.write(tasksJson.toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("ideas.json")); zip.write(ideasJson.toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("preferences.json")); zip.write(prefsJson.toByteArray()); zip.closeEntry()
            zip.putNextEntry(ZipEntry("checksum.sha256")); zip.write(checksum.toByteArray()); zip.closeEntry()
        }
        prefs.setLastSuccess(fileName, "", System.currentTimeMillis())
        return out.toByteArray()
    }

    override suspend fun restoreBackup(bytes: ByteArray, password: String?): Result<BackupInfo> {
        return try {
            val entries = mutableMapOf<String, String>()
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var e = zip.nextEntry
                while (e != null) {
                    entries[e.name] = zip.readBytes().decodeToString()
                    e = zip.nextEntry
                }
            }
            val tasksJson = entries["tasks.json"] ?: return Result.failure(IllegalStateException("Missing tasks.json"))
            val ideasJson = entries["ideas.json"] ?: return Result.failure(IllegalStateException("Missing ideas.json"))
            val prefsJson = entries["preferences.json"] ?: "{}"
            val checksum = entries["checksum.sha256"]?.trim() ?: ""
            if (checksum.isNotEmpty() && checksum != sha256(tasksJson + ideasJson + prefsJson)) {
                return Result.failure(IllegalStateException("Checksum mismatch - backup is corrupted"))
            }
            val tasks = json.decodeFromString(ListSerializer(TaskBackupDto.serializer()), tasksJson)
            val ideas = json.decodeFromString(ListSerializer(IdeaBackupDto.serializer()), ideasJson)

            // REAL RESTORE - atomic, replaces current data
            db.withTransaction {
                db.taskDao().deleteAllTasks()
                db.taskDao().insertAllTasks(tasks.map { it.toEntity() })
                db.ideaDao().deleteAllIdeas()
                db.ideaDao().insertAllIdeas(ideas.map { it.toEntity() })
            }
            val manifestJson = entries["manifest.json"] ?: ""
            val fileName = try { json.decodeFromString(BackupManifestDto.serializer(), manifestJson).let { "recall-backup-restored.recallbackup" } } catch (e: Exception) { "recall-backup-restored.recallbackup" }
            Result.success(BackupInfo(fileName = fileName))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyBackup(bytes: ByteArray, password: String?): Boolean {
        return try {
            var hasManifest = false; var hasTasks = false
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "manifest.json") hasManifest = true
                    if (entry.name == "tasks.json") hasTasks = true
                    entry = zip.nextEntry
                }
            }
            hasManifest && hasTasks
        } catch (e: Exception) { false }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
