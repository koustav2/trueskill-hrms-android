package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.AdminSummary
import com.trueskill.hrms.feature.admin.domain.GetAdminSummaryUseCase
import com.trueskill.hrms.feature.auth.domain.usecase.LogoutUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminDashboardUiState(
    val loading: Boolean = true,
    val summary: AdminSummary? = null,
)

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val getSummary: GetAdminSummaryUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminDashboardUiState())
    val state: StateFlow<AdminDashboardUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            when (val res = getSummary()) {
                is Resource.Success -> _state.update { it.copy(loading = false, summary = res.data) }
                else -> _state.update { it.copy(loading = false) }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch { logoutUseCase(); onDone() }
    }
}
