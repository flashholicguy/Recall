package com.sahilos.recall.domain.model

enum class TaskPriority(val displayName: String, val rank: Int) {
    CRITICAL("Critical", 4),
    HIGH("High", 3),
    NORMAL("Normal", 2),
    LOW("Low", 1);

    companion object {
        fun fromStorageValue(raw: String): TaskPriority =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NORMAL
    }
}
