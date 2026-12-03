package com.sahilos.recall.domain.model

enum class TaskCategory(val displayName: String) {
    WORK("Work"),
    STUDY("Study"),
    PERSONAL_PROJECT("Personal Project"),
    FAMILY("Family"),
    PERSONAL("Personal"),
    ENTERTAINMENT("Entertainment"),
    ADMIN("Admin");

    companion object {
        fun fromStorageValue(raw: String): TaskCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: PERSONAL
    }
}
