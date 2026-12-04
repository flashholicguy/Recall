package com.sahilos.recall.domain.model

data class BackupInfo(
    val fileName: String = "",
    val createdAt: Long = 0L,
    val taskCount: Int = 0,
    val ideaCount: Int = 0,
    val isEncrypted: Boolean = false,
    val checksum: String = ""
)
