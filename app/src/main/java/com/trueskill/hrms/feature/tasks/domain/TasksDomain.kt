package com.trueskill.hrms.feature.tasks.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class Task(
    val id: String,
    val title: String,
    val dueDate: String?,
    val priority: String,
    val status: String,
)

interface TasksRepository {
    suspend fun list(): Resource<List<Task>>
    suspend fun updateStatus(id: String, status: String): Resource<Task>
    suspend fun create(title: String, dueDate: String?, priority: String): Resource<Task>
}

class GetTasksUseCase @Inject constructor(private val repo: TasksRepository) {
    suspend operator fun invoke() = repo.list()
}
class UpdateTaskStatusUseCase @Inject constructor(private val repo: TasksRepository) {
    suspend operator fun invoke(id: String, status: String) = repo.updateStatus(id, status)
}
class CreateTaskUseCase @Inject constructor(private val repo: TasksRepository) {
    suspend operator fun invoke(title: String, dueDate: String?, priority: String): Resource<Task> {
        if (title.isBlank()) return Resource.Error("Title is required")
        return repo.create(title.trim(), dueDate?.ifBlank { null }, priority)
    }
}
