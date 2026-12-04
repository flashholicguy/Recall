package com.sahilos.recall.data.local.backup
import kotlinx.serialization.Serializable
@Serializable data class BackupFileDto(val manifest: BackupManifestDto, val tasks: List<TaskBackupDto>, val ideas: List<IdeaBackupDto>, val preferences: PreferencesBackupDto)
@Serializable data class BackupManifestDto(val backupVersion: Int = 1, val appVersion: String, val createdAtIso: String, val taskCount: Int, val ideaCount: Int, val isEncrypted: Boolean, val encryption: String = "none", val checksum: String = "")
@Serializable data class TaskBackupDto(val id: String, val title: String, val description: String, val category: String, val priority: String, val status: String, val dueAt: Long? = null, val scheduledAt: Long? = null, val createdAt: Long, val updatedAt: Long, val completedAt: Long? = null, val isDeleted: Boolean = false)
@Serializable data class IdeaBackupDto(val id: Int, val text: String, val createdAt: Long, val isPinned: Boolean = false)
@Serializable data class PreferencesBackupDto(val backupEnabled: Boolean, val backupDestination: String, val backupAutoEnabled: Boolean, val backupAutoInterval: String, val backupReminderEnabled: Boolean, val backupReminderIntervalDays: Int, val backupKeepCount: Int)
