package com.sahilos.recall.feature.backup

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.sahilos.recall.data.worker.BackupWorker
import com.sahilos.recall.domain.usecase.backup.CreateBackupUseCase
import com.sahilos.recall.domain.usecase.backup.RestoreBackupUseCase
import com.sahilos.recall.domain.usecase.backup.ScheduleBackupUseCase
import com.sahilos.recall.domain.usecase.backup.VerifyBackupUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BackupViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val createBackup: CreateBackupUseCase,
    private val verifyBackup: VerifyBackupUseCase,
    private val restoreBackup: RestoreBackupUseCase,
    private val scheduleBackup: ScheduleBackupUseCase
) : ViewModel() {
    private val _status = MutableStateFlow("Ready")
    val status: StateFlow<String> = _status
    private var lastBytes: ByteArray? = null
    fun getLastBytes(): ByteArray? = lastBytes

    fun onImportAndRestore(bytes: ByteArray) {
        viewModelScope.launch {
            lastBytes = bytes
            _status.value = "Restoring..."
            val r = restoreBackup(bytes, null)
            _status.value = if (r.isSuccess) "Restored OK - check Tasks / Brain" else "Restore failed: ${r.exceptionOrNull()?.message}"
        }
    }

    fun onCreateBackup() {
        viewModelScope.launch {
            _status.value = "Creating..."
            try {
                lastBytes = createBackup(null)
                _status.value = "Backup created: ${lastBytes?.size} bytes - tap Export to save"
                scheduleBackup()
            } catch (e: Exception) { _status.value = "Failed: ${e.message}" }
        }
    }

    fun onVerifyBackup() {
        viewModelScope.launch {
            val b = lastBytes ?: run { _status.value = "No backup yet"; return@launch }
            _status.value = if (verifyBackup(b, null)) "Verified OK" else "Verify FAILED"
        }
    }

    // TEMP TEST ONLY - delete after V0.3-A verified
    fun onTestAutoBackup() {
        _status.value = "Testing auto-backup..."
        val req = OneTimeWorkRequestBuilder<BackupWorker>().build()
        WorkManager.getInstance(context).enqueue(req)
        _status.value = "Auto-backup worker enqueued - check Shizuku in 5 sec"
    }
}
