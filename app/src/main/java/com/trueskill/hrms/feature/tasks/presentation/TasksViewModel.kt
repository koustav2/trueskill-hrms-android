package com.trueskill.hrms.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.tasks.domain.CreateTaskUseCase
import com.trueskill.hrms.feature.tasks.domain.GetTasksUseCase
import com.trueskill.hrms.feature.tasks.domain.Task
import com.trueskill.hrms.feature.tasks.domain.UpdateTaskStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Status filter tabs shown above the task list. */
enum class TaskFilter(val label: String, val status: String?) {
    ALL("All", null),
    NOT_DONE("To-Do", "NOT_DONE"),
    IN_PROGRESS("In Progress", "IN_PROGRESS"),
    COMPLETED("Completed", "COMPLETED"),
}

data class TasksUiState(
    val loading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val filter: TaskFilter = TaskFilter.ALL,
    val updatingId: String? = null,
    val error: String? = null,
    // Create form
    val showForm: Boolean = false,
    val title: String = "",
    val dueDate: String = "",
    val priority: String = "MEDIUM",
    val submitting: Boolean = false,
    val formError: String? = null,
) {
    val counts: Map<String, Int>
        get() = mapOf(
            "NOT_DONE" to tasks.count { it.status == "NOT_DONE" },
            "IN_PROGRESS" to tasks.count { it.status == "IN_PROGRESS" },
            "COMPLETED" to tasks.count { it.status == "COMPLETED" },
        )
    val visibleTasks: List<Task>
        get() = filter.status?.let { s -> tasks.filter { it.status == s } } ?: tasks
}

@HiltViewModel
class TasksViewModel @Inject constructor(
    private val getTasks: GetTasksUseCase,
    private val updateStatus: UpdateTaskStatusUseCase,
    private val createTask: CreateTaskUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(TasksUiState())
    val state: StateFlow<TasksUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getTasks()) {
                is Resource.Success -> _state.update { it.copy(loading = false, tasks = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun onFilter(filter: TaskFilter) = _state.update { it.copy(filter = filter) }

    /** Explicitly set a task's status (enterprise-style: pick the exact state). */
    fun setStatus(taskId: String, status: String) {
        _state.update { it.copy(updatingId = taskId) }
        viewModelScope.launch {
            when (updateStatus(taskId, status)) {
                is Resource.Success -> { _state.update { it.copy(updatingId = null) }; load() }
                is Resource.Error -> _state.update { it.copy(updatingId = null) }
                Resource.Loading -> Unit
            }
        }
    }

    fun toggleForm() = _state.update { it.copy(showForm = !it.showForm, formError = null) }
    fun onTitle(v: String) = _state.update { it.copy(title = v) }
    fun onDueDate(v: String) = _state.update { it.copy(dueDate = v) }
    fun onPriority(v: String) = _state.update { it.copy(priority = v) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(submitting = true, formError = null) }
        viewModelScope.launch {
            when (val res = createTask(s.title, s.dueDate, s.priority)) {
                is Resource.Success -> {
                    _state.update { it.copy(submitting = false, showForm = false, title = "", dueDate = "", priority = "MEDIUM") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(submitting = false, formError = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
