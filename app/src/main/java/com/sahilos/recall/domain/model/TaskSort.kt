package com.sahilos.recall.domain.model

enum class TaskSort(val label: String) {
    DUE_DATE_ASC("Due Date"),
    SCHEDULED_ASC("Scheduled Time"),
    PRIORITY_DESC("Priority"),
    CREATED_DESC("Newest First"),
    UPDATED_DESC("Recently Updated")
}
