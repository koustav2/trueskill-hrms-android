package com.trueskill.hrms.feature.tasks.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
data class TaskDto(
    val id: String,
    val title: String,
    val dueDate: String? = null,
    val priority: String = "MEDIUM",
    val status: String = "NOT_DONE",
)

@Serializable
data class CreateTaskRequest(val title: String, val dueDate: String? = null, val priority: String = "MEDIUM")

@Serializable
data class UpdateTaskStatusRequest(val status: String)

interface TasksApi {
    @GET("tasks")
    suspend fun list(): ApiEnvelope<List<TaskDto>>

    @POST("tasks")
    suspend fun create(@Body body: CreateTaskRequest): ApiEnvelope<TaskDto>

    @PATCH("tasks/{id}/status")
    suspend fun updateStatus(@Path("id") id: String, @Body body: UpdateTaskStatusRequest): ApiEnvelope<TaskDto>
}
