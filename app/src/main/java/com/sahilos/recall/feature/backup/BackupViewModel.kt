package com.sahilos.recall.feature.backup

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sahilos.recall.core.datastore.BackupPreferences
import com.sahilos.recall.domain.model.AutoBackupFile
import com.sahilos.recall.domain.usecase.backup.CreateBackupUseCase
import com.sahilos.recall.domain.usecase.backup.DoAutoBackupNowUseCase
import com.sahilos.recall.domain.usecase.backup.ListAutoBackupsUseCase
import com.sahilos.recall.domain.usecase.backup.RestoreBackupUseCase
import com.sahilos.recall.domain.usecase.backup.VerifyBackupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val createBackup: CreateBackupUseCase,
    private val verifyBackup: VerifyBackupUseCase,
    private val restoreBackup: RestoreBackupUseCase,
    private val listAutoBackups: ListAutoBackupsUseCase,
    private val doAutoBackupNow: DoAutoBackupNowUseCase,
    prefs: BackupPreferences
) : ViewModel() {
    private val _status = MutableStateFlow("Ready")
    private val _dialog = MutableStateFlow<String?>(null)
    val dialog: StateFlow<String?> = _dialog.asStateFlow()
    fun dismissDialog() { _dialog.value = null }
    val status: StateFlow<String> = _status

    private val _autoBackups = MutableStateFlow<List<AutoBackupFile>>(emptyList())
    val autoBackups: StateFlow<List<AutoBackupFile>> = _autoBackups.asStateFlow()

    private val _trashedBackups = MutableStateFlow<List<AutoBackupFile>>(emptyList())
    val trashedBackups: StateFlow<List<AutoBackupFile>> = _trashedBackups.asStateFlow()

    val lastAutoBackupAt: StateFlow<Long> = prefs.backupLastSuccessAt.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)
    val lastAutoBackupFile: StateFlow<String> = prefs.backupLastFileName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    private var lastBytes: ByteArray? = null
    fun getLastBytes(): ByteArray? = lastBytes

    init { refreshHistory() }

    fun refreshHistory() {
        viewModelScope.launch {
            _autoBackups.value = listAutoBackups()
            val trashDir = File(context.filesDir, "auto_backups_trash")
            _trashedBackups.value = if (!trashDir.exists()) {
                emptyList()
            } else {
                (trashDir.listFiles() ?: emptyArray())
                    .filter { it.isFile && it.name.endsWith(".recallbackup") }
                    .sortedByDescending { it.lastModified() }
                    .map { AutoBackupFile(it.name, it.absolutePath, it.length(), it.lastModified()) }
            }
        }
    }

    fun onRunAutoBackupNow() {
        viewModelScope.launch {
            _status.value = "Backing up now..."
            _dialog.value = "Backing up now..."
            try {
                val name = doAutoBackupNow()
                refreshHistory()
                val msg = "Backup done: $name"
                _status.value = msg
                _dialog.value = msg
            } catch (e: Exception) {
                val msg = "Backup failed: ${e.message}"
                _status.value = msg
                _dialog.value = msg
            }
        }
    }

    fun onImportAndRestore(bytes: ByteArray) {
        viewModelScope.launch {
            lastBytes = bytes
            _dialog.value = "Restoring backup..."
            _status.value = "Restoring..."
            val r = restoreBackup(bytes, null)
            val msg = if (r.isSuccess) "Restored OK - check Tasks / Brain" else "Restore failed: ${r.exceptionOrNull()?.message}"
            _status.value = msg
            _dialog.value = msg
        }
    }

    fun onCreateBackup() {
        viewModelScope.launch {
            _status.value = "Creating..."
            try {
                lastBytes = createBackup(null)
                _status.value = "Backup created: ${lastBytes?.size} bytes - tap Export to save"
            } catch (e: Exception) { _status.value = "Failed: ${e.message}" }
        }
    }

    fun onVerifyBackup() {
        viewModelScope.launch {
            val b = lastBytes ?: run { _status.value = "No backup yet"; return@launch }
            _status.value = if (verifyBackup(b, null)) "Verified OK" else "Verify FAILED"
        }
    }

    fun onRestoreAutoBackup(file: AutoBackupFile) {
        viewModelScope.launch {
            _dialog.value = "Restoring ${file.name}..."
            _status.value = "Restoring ${file.name}..."
            try {
                val bytes = File(file.path).readBytes()
                val r = restoreBackup(bytes, null)
                val msg = if (r.isSuccess) "Restored ${file.name} OK - check Tasks / Brain" else "Restore failed: ${r.exceptionOrNull()?.message}"
                _status.value = msg
                _dialog.value = msg
            } catch (e: Exception) {
                _status.value = "Restore failed: ${e.message}"
                _dialog.value = "Restore failed: ${e.message}"
            }
        }
    }

    fun onDeleteAutoBackup(file: AutoBackupFile) {
        viewModelScope.launch {
            val src = File(file.path)
            val trashDir = File(context.filesDir, "auto_backups_trash").apply { mkdirs() }
            val dest = File(trashDir, src.name)
            if (src.renameTo(dest)) {
                _status.value = "Moved ${file.name} to Trash"
                refreshHistory()
            } else {
                _status.value = "Move to trash failed"
            }
        }
    }

    fun onRestoreTrashedBackup(file: AutoBackupFile) {
        viewModelScope.launch {
            val src = File(file.path)
            val activeDir = File(context.filesDir, "auto_backups").apply { mkdirs() }
            val dest = File(activeDir, src.name)
            if (src.renameTo(dest)) {
                _status.value = "Restored ${file.name} from Trash"
                refreshHistory()
            } else {
                _status.value = "Restore from trash failed"
            }
        }
    }

    fun onDeleteTrashedBackupPermanently(file: AutoBackupFile) {
        viewModelScope.launch {
            if (File(file.path).delete()) {
                _status.value = "Deleted ${file.name} permanently"
                refreshHistory()
            } else {
                _status.value = "Permanent delete failed"
            }
        }
    }
}
