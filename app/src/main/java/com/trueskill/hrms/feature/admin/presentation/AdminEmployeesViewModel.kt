package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.Employee
import com.trueskill.hrms.feature.admin.domain.GetEmployeesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminEmployeesUiState(
    val loading: Boolean = true,
    val employees: List<Employee> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class AdminEmployeesViewModel @Inject constructor(
    private val getEmployees: GetEmployeesUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminEmployeesUiState())
    val state: StateFlow<AdminEmployeesUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getEmployees(null)) {
                is Resource.Success -> _state.update { it.copy(loading = false, employees = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
