package com.sahilos.recall.domain.usecase.backup

import com.sahilos.recall.domain.model.BackupInfo
import com.sahilos.recall.domain.repository.BackupRepository
import javax.inject.Inject

class RestoreBackupUseCase @Inject constructor(
    private val repo: BackupRepository
) {
    suspend operator fun invoke(
        bytes: ByteArray,
        password: String? = null
    ): Result<BackupInfo> {
        return repo.restoreBackup(bytes, password)
    }
}
