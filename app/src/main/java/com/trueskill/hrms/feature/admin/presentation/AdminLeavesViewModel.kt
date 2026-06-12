package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.AdminLeave
import com.trueskill.hrms.feature.admin.domain.DecideLeaveUseCase
import com.trueskill.hrms.feature.admin.domain.GetPendingLeavesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminLeavesUiState(
    val loading: Boolean = true,
    val leaves: List<AdminLeave> = emptyList(),
    val working: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AdminLeavesViewModel @Inject constructor(
    private val getPending: GetPendingLeavesUseCase,
    private val decideLeave: DecideLeaveUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminLeavesUiState())
    val state: StateFlow<AdminLeavesUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getPending()) {
                is Resource.Success -> _state.update { it.copy(loading = false, leaves = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun decide(id: String, status: String) {
        _state.update { it.copy(working = true, error = null) }
        viewModelScope.launch {
            when (val res = decideLeave(id, status, null)) {
                is Resource.Success -> { _state.update { it.copy(working = false) }; load() }
                is Resource.Error -> _state.update { it.copy(working = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
