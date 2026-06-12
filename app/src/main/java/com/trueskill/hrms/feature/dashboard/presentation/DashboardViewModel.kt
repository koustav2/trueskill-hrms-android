package com.trueskill.hrms.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.attendance.domain.GetTodayAttendanceUseCase
import com.trueskill.hrms.feature.auth.domain.usecase.LogoutUseCase
import com.trueskill.hrms.feature.leave.domain.usecase.GetLeaveBalanceUseCase
import com.trueskill.hrms.feature.profile.domain.usecase.GetProfileUseCase
import com.trueskill.hrms.feature.tasks.domain.GetTasksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LeaveBalanceItem(val label: String, val remaining: Int, val total: Int)
data class TaskItem(val title: String, val date: String, val priority: String, val status: String)

data class DashboardUiState(
    val greetingName: String = "there",
    val employeeCode: String = "",
    val designation: String = "",
    val checkInTime: String = "--:--",
    val checkOutTime: String = "--:--",
    val leaveBalance: List<LeaveBalanceItem> = emptyList(),
    val tasks: List<TaskItem> = emptyList(),
)

private val LEAVE_LABELS = mapOf(
    "CL" to "Casual Leave (CL)",
    "SL" to "Sick Leave (SL)",
    "PL" to "Privilege Leave (PL)",
    "ML" to "Maternity Leave (ML)",
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val getTodayAttendance: GetTodayAttendanceUseCase,
    private val getLeaveBalance: GetLeaveBalanceUseCase,
    private val getTasks: GetTasksUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            (getProfileUseCase() as? Resource.Success)?.data?.let { p ->
                _state.update { it.copy(greetingName = p.fullName, employeeCode = p.employeeCode ?: "", designation = p.designation ?: "") }
            }
            (getTodayAttendance() as? Resource.Success)?.data?.let { a ->
                _state.update {
                    it.copy(
                        checkInTime = a.checkIn?.take(16)?.replace("T", " ") ?: "--:--",
                        checkOutTime = a.checkOut?.take(16)?.replace("T", " ") ?: "--:--",
                    )
                }
            }
            (getLeaveBalance() as? Resource.Success)?.data?.let { balances ->
                _state.update {
                    it.copy(leaveBalance = balances.map { b -> LeaveBalanceItem(LEAVE_LABELS[b.type] ?: b.type, b.remaining, b.total) })
                }
            }
            (getTasks() as? Resource.Success)?.data?.let { tasks ->
                _state.update {
                    it.copy(tasks = tasks.take(5).map { t -> TaskItem(t.title, t.dueDate ?: "", t.priority, t.status) })
                }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
