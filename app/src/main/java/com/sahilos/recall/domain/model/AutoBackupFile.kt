package com.sahilos.recall.domain.model

data class AutoBackupFile(
    val name: String,
    val path: String,
    val sizeBytes: Long,
    val timestamp: Long
)
