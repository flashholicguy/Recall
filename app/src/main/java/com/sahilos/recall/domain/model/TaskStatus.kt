package com.sahilos.recall.domain.model

enum class TaskStatus(val displayName: String) {
    INBOX("Inbox"),
    NOT_STARTED("Not Started"),
    IN_PROGRESS("In Progress"),
    WAITING("Waiting"),
    DONE("Done"),
    CANCELLED("Cancelled");

    val isTerminal: Boolean
        get() = this == DONE || this == CANCELLED

    companion object {
        fun fromStorageValue(raw: String): TaskStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INBOX
    }
}
