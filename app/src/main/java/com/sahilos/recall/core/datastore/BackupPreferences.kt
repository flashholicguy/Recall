package com.sahilos.recall.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.backupDataStore: DataStore<Preferences> by preferencesDataStore(name = "backup_preferences")

@Singleton
class BackupPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val dataStore = context.backupDataStore

    companion object {
        val BACKUP_ENABLED = booleanPreferencesKey("backup_enabled")
        val BACKUP_DESTINATION = stringPreferencesKey("backup_destination")
        val BACKUP_AUTO_ENABLED = booleanPreferencesKey("backup_auto_enabled")
        val BACKUP_AUTO_INTERVAL = stringPreferencesKey("backup_auto_interval")
        val BACKUP_LAST_SUCCESS_AT = longPreferencesKey("backup_last_success_at")
        val BACKUP_LAST_FILE_NAME = stringPreferencesKey("backup_last_file_name")
        val BACKUP_LAST_FILE_URI = stringPreferencesKey("backup_last_file_uri")
        val BACKUP_REMINDER_ENABLED = booleanPreferencesKey("backup_reminder_enabled")
        val BACKUP_REMINDER_INTERVAL_DAYS = intPreferencesKey("backup_reminder_interval_days")
        val BACKUP_REMINDER_COUNTDOWN_SEC = intPreferencesKey("backup_reminder_countdown_sec")
        val BACKUP_ENCRYPTION_ENABLED = booleanPreferencesKey("backup_encryption_enabled")
        val BACKUP_ENCRYPTION_HINT = stringPreferencesKey("backup_encryption_hint")
        val BACKUP_KEEP_COUNT = intPreferencesKey("backup_keep_count")
    }

    val backupEnabled: Flow<Boolean> = dataStore.data.map { it[BACKUP_ENABLED] ?: false }
    val backupDestination: Flow<String> = dataStore.data.map { it[BACKUP_DESTINATION] ?: "LOCAL" }
    val backupAutoEnabled: Flow<Boolean> = dataStore.data.map { it[BACKUP_AUTO_ENABLED] ?: false }
    val backupReminderCountdownSec: Flow<Int> = dataStore.data.map { it[BACKUP_REMINDER_COUNTDOWN_SEC] ?: 10 }
    val backupLastFileName: Flow<String> = dataStore.data.map { it[BACKUP_LAST_FILE_NAME] ?: "" }
    val backupLastSuccessAt: Flow<Long> = dataStore.data.map { it[BACKUP_LAST_SUCCESS_AT] ?: 0L }

    suspend fun setBackupEnabled(value: Boolean) {
        dataStore.edit { it[BACKUP_ENABLED] = value }
    }

    suspend fun setLastSuccess(fileName: String, fileUri: String, timestamp: Long) {
        dataStore.edit {
            it[BACKUP_LAST_SUCCESS_AT] = timestamp
            it[BACKUP_LAST_FILE_NAME] = fileName
            it[BACKUP_LAST_FILE_URI] = fileUri
        }
    }
}
