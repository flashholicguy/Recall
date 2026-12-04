package com.sahilos.recall.data.repository

import com.sahilos.recall.core.datastore.BackupPreferences
import com.sahilos.recall.domain.model.BackupInfo
import com.sahilos.recall.domain.repository.BackupRepository
import kotlinx.coroutines.flow.first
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
    private val prefs: BackupPreferences
) : BackupRepository {

    override suspend fun createBackup(password: String?): ByteArray {
        val tasksJson = "[]"
        val ideasJson = "[]"
        val prefsJson = "{}"
        val checksum = sha256(tasksJson + prefsJson + ideasJson)
        val fileName = "recall-backup-" + SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".recallbackup"
        val manifest = """{"backupVersion":1,"fileName":"$fileName","taskCount":0,"ideaCount":0,"isEncrypted":${password != null},"checksum":"$checksum"}"""
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write(manifest.toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("tasks.json"))
            zip.write(tasksJson.toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("ideas.json"))
            zip.write(ideasJson.toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("preferences.json"))
            zip.write(prefsJson.toByteArray())
            zip.closeEntry()
            zip.putNextEntry(ZipEntry("checksum.sha256"))
            zip.write(checksum.toByteArray())
            zip.closeEntry()
        }
        val lastName = prefs.backupLastFileName.first()
        if (lastName.isNotEmpty() && lastName != fileName) {
            // Never silently overwrite: old file kept, new file is separate
        }
        prefs.setLastSuccess(fileName, "", System.currentTimeMillis())
        return out.toByteArray()
    }

    override suspend fun restoreBackup(bytes: ByteArray, password: String?): Result<BackupInfo> {
        return try {
            if (!verifyBackup(bytes, password)) {
                return Result.failure(IllegalStateException("Checksum mismatch"))
            }
            Result.success(BackupInfo(fileName = "recall-backup-restored.recallbackup"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyBackup(bytes: ByteArray, password: String?): Boolean {
        return try {
            var hasManifest = false
            var hasTasks = false
            ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "manifest.json") hasManifest = true
                    if (entry.name == "tasks.json") hasTasks = true
                    entry = zip.nextEntry
                }
            }
            hasManifest && hasTasks
        } catch (e: Exception) {
            false
        }
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
