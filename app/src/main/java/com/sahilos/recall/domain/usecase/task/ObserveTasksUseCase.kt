package com.sahilos.recall.domain.usecase.task

import com.sahilos.recall.domain.model.Task
import com.sahilos.recall.domain.model.TaskFilter
import com.sahilos.recall.domain.model.TaskSort
import com.sahilos.recall.domain.repository.TaskRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveTasksUseCase @Inject constructor(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(
        filter: TaskFilter = TaskFilter.All,
        sort: TaskSort = TaskSort.DUE_DATE_ASC,
        searchQuery: String = ""
    ): Flow<List<Task>> = taskRepository.observeTasks(
        filter = filter,
        sort = sort,
        searchQuery = searchQuery
    )
}
