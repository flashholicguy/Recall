package com.sahilos.recall.domain.model

data class DashboardSummary(
    val overdueTasks: List<Task> = emptyList(),
    val todayTasks: List<Task> = emptyList(),
    val upcomingTasks: List<Task> = emptyList(),
    val recentlyUpdatedTasks: List<Task> = emptyList(),
    val completedCount: Int = 0,
    val activeCount: Int = 0
) {
    val totalCount: Int
        get() = completedCount + activeCount

    val completionProgress: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
}
