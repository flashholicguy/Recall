package com.sahilos.recall.domain.model
sealed interface TaskFilter {
    data object All : TaskFilter
    data object Inbox : TaskFilter
    data object Today : TaskFilter
    data object Upcoming : TaskFilter
    data object Overdue : TaskFilter
    data object Completed : TaskFilter
    data object Cancelled : TaskFilter
    data class ByCategory(val category: TaskCategory) : TaskFilter
}
