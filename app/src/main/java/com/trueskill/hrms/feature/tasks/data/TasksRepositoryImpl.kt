package com.trueskill.hrms.feature.tasks.data

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.tasks.domain.Task
import com.trueskill.hrms.feature.tasks.domain.TasksRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TasksRepositoryImpl @Inject constructor(
    private val api: TasksApi,
) : TasksRepository {

    override suspend fun list(): Resource<List<Task>> =
        when (val res = safeApiCall { api.list() }) {
            is Resource.Success -> Resource.Success(res.data.map { it.toDomain() })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun updateStatus(id: String, status: String): Resource<Task> =
        when (val res = safeApiCall { api.updateStatus(id, UpdateTaskStatusRequest(status)) }) {
            is Resource.Success -> Resource.Success(res.data.toDomain())
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun create(title: String, dueDate: String?, priority: String): Resource<Task> =
        when (val res = safeApiCall { api.create(CreateTaskRequest(title, dueDate, priority)) }) {
            is Resource.Success -> Resource.Success(res.data.toDomain())
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
}

private fun TaskDto.toDomain() = Task(id, title, dueDate, priority, status)
