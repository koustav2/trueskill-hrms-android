package com.trueskill.hrms.feature.attendance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.location.Coordinates
import com.trueskill.hrms.core.location.LocationProvider
import com.trueskill.hrms.feature.attendance.domain.Attendance
import com.trueskill.hrms.feature.attendance.domain.CheckInUseCase
import com.trueskill.hrms.feature.attendance.domain.CheckOutUseCase
import com.trueskill.hrms.feature.attendance.domain.GetAttendanceHistoryUseCase
import com.trueskill.hrms.feature.attendance.domain.GetTodayAttendanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AttendanceUiState(
    val loading: Boolean = true,
    val today: Attendance? = null,
    val history: List<Attendance> = emptyList(),
    val actionInProgress: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val getToday: GetTodayAttendanceUseCase,
    private val checkInUseCase: CheckInUseCase,
    private val checkOutUseCase: CheckOutUseCase,
    private val getHistory: GetAttendanceHistoryUseCase,
    private val locationProvider: LocationProvider,
) : ViewModel() {
    private val _state = MutableStateFlow(AttendanceUiState())
    val state: StateFlow<AttendanceUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getToday()) {
                is Resource.Success -> _state.update { it.copy(loading = false, today = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
            when (val h = getHistory(null, null)) {
                is Resource.Success -> _state.update { it.copy(history = h.data) }
                else -> Unit
            }
        }
    }

    /** Check-in requires a live selfie; full location is captured best-effort. */
    fun checkIn(selfieUri: String) = action { loc -> checkInUseCase(selfieUri, loc?.lat, loc?.lng, loc?.address) }
    fun checkOut() = action { loc -> checkOutUseCase(loc?.lat, loc?.lng, loc?.address) }

    /** Surface a UI-side error (e.g. a denied camera permission). */
    fun reportError(message: String) = _state.update { it.copy(error = message) }

    private fun action(block: suspend (Coordinates?) -> Resource<Attendance>) {
        _state.update { it.copy(actionInProgress = true, error = null, message = null) }
        viewModelScope.launch {
            val loc = locationProvider.current()
            when (val res = block(loc)) {
                is Resource.Success -> {
                    _state.update { it.copy(actionInProgress = false, today = res.data, message = "Done") }
                    refresh()
                }
                is Resource.Error -> _state.update { it.copy(actionInProgress = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
