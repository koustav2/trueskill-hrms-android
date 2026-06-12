package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.navigation.Screen
import com.trueskill.hrms.feature.admin.domain.AdminAttendance
import com.trueskill.hrms.feature.admin.domain.GetAdminAttendanceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminAttendanceUiState(
    val employeeName: String = "",
    val selectedDate: String? = null,
    val loading: Boolean = true,
    val records: List<AdminAttendance> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class AdminAttendanceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAttendance: GetAdminAttendanceUseCase,
) : ViewModel() {
    private val userId: String = checkNotNull(savedStateHandle[Screen.AdminAttendance.ARG_USER])
    private val employeeName: String = savedStateHandle[Screen.AdminAttendance.ARG_NAME] ?: ""

    private val _state = MutableStateFlow(AdminAttendanceUiState(employeeName = employeeName))
    val state: StateFlow<AdminAttendanceUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getAttendance(date = _state.value.selectedDate, userId = userId)) {
                is Resource.Success -> _state.update { it.copy(loading = false, records = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    /** Filter to a single 'YYYY-MM-DD' date (null clears the filter). */
    fun onDateSelected(date: String?) {
        _state.update { it.copy(selectedDate = date) }
        load()
    }
}
