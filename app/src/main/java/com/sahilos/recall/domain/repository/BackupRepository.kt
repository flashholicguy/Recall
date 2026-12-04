package com.sahilos.recall.domain.repository

import com.sahilos.recall.domain.model.BackupInfo

interface BackupRepository {
    suspend fun createBackup(password: String? = null): ByteArray
    suspend fun restoreBackup(bytes: ByteArray, password: String? = null): Result<BackupInfo>
    suspend fun verifyBackup(bytes: ByteArray, password: String? = null): Boolean
}
