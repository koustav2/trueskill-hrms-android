package com.trueskill.hrms.feature.leave.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.leave.domain.model.Leave
import com.trueskill.hrms.feature.leave.domain.model.LeaveBalance
import com.trueskill.hrms.feature.leave.domain.model.LeaveTab
import com.trueskill.hrms.feature.leave.domain.usecase.ApplyLeaveUseCase
import com.trueskill.hrms.feature.leave.domain.usecase.GetLeaveBalanceUseCase
import com.trueskill.hrms.feature.leave.domain.usecase.GetLeavesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LeaveUiState(
    val selectedTab: LeaveTab = LeaveTab.APPLIED,
    val loading: Boolean = true,
    val leaves: List<Leave> = emptyList(),
    val balances: List<LeaveBalance> = emptyList(),
    val error: String? = null,
    // Apply form
    val showForm: Boolean = false,
    val formType: String = "CL",
    val startDate: String = "",
    val endDate: String = "",
    val remarks: String = "",
    val submitting: Boolean = false,
    val formError: String? = null,
)

@HiltViewModel
class LeaveViewModel @Inject constructor(
    private val getLeavesUseCase: GetLeavesUseCase,
    private val getBalanceUseCase: GetLeaveBalanceUseCase,
    private val applyLeaveUseCase: ApplyLeaveUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(LeaveUiState())
    val state: StateFlow<LeaveUiState> = _state.asStateFlow()

    init {
        load(LeaveTab.APPLIED)
        loadBalance()
    }

    fun onTabSelected(tab: LeaveTab) {
        _state.update { it.copy(selectedTab = tab) }
        load(tab)
    }

    /** Reloads the current tab and the leave balances. */
    fun refresh() {
        load(_state.value.selectedTab)
        loadBalance()
    }

    private fun load(tab: LeaveTab) {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getLeavesUseCase(tab.apiValue)) {
                is Resource.Success -> _state.update { it.copy(loading = false, leaves = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message, leaves = emptyList()) }
                Resource.Loading -> Unit
            }
        }
    }

    private fun loadBalance() {
        viewModelScope.launch {
            when (val res = getBalanceUseCase()) {
                is Resource.Success -> _state.update { it.copy(balances = res.data) }
                else -> Unit
            }
        }
    }

    fun toggleForm() = _state.update { it.copy(showForm = !it.showForm, formError = null) }
    fun onType(v: String) = _state.update { it.copy(formType = v) }
    fun onStart(v: String) = _state.update { it.copy(startDate = v) }
    fun onEnd(v: String) = _state.update { it.copy(endDate = v) }
    fun onRemarks(v: String) = _state.update { it.copy(remarks = v) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(submitting = true, formError = null) }
        viewModelScope.launch {
            when (val res = applyLeaveUseCase(s.formType, s.startDate, s.endDate, s.remarks.ifBlank { null })) {
                is Resource.Success -> {
                    _state.update { it.copy(submitting = false, showForm = false, startDate = "", endDate = "", remarks = "", selectedTab = LeaveTab.APPLIED) }
                    load(LeaveTab.APPLIED)
                    loadBalance()
                }
                is Resource.Error -> _state.update { it.copy(submitting = false, formError = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
