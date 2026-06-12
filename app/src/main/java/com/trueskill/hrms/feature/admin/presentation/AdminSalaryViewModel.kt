package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.Employee
import com.trueskill.hrms.feature.admin.domain.GetEmployeesUseCase
import com.trueskill.hrms.feature.admin.domain.IssueSalaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminSalaryUiState(
    val employees: List<Employee> = emptyList(),
    val selected: Employee? = null,
    val month: String = "",
    val year: String = "",
    val gross: String = "",
    val deductions: String = "",
    val submitting: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

@HiltViewModel
class AdminSalaryViewModel @Inject constructor(
    private val getEmployees: GetEmployeesUseCase,
    private val issueSalary: IssueSalaryUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminSalaryUiState())
    val state: StateFlow<AdminSalaryUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            when (val res = getEmployees(null)) {
                is Resource.Success -> _state.update { it.copy(employees = res.data.filter { e -> e.status == "ACTIVE" }) }
                else -> Unit
            }
        }
    }

    fun onSelect(e: Employee) = _state.update { it.copy(selected = e, error = null) }
    fun onMonth(v: String) = _state.update { it.copy(month = v.filter(Char::isDigit).take(2)) }
    fun onYear(v: String) = _state.update { it.copy(year = v.filter(Char::isDigit).take(4)) }
    fun onGross(v: String) = _state.update { it.copy(gross = v.filter { c -> c.isDigit() || c == '.' }) }
    fun onDeductions(v: String) = _state.update { it.copy(deductions = v.filter { c -> c.isDigit() || c == '.' }) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(submitting = true, error = null, message = null) }
        viewModelScope.launch {
            val res = issueSalary(
                userId = s.selected?.id.orEmpty(),
                month = s.month.toIntOrNull() ?: 0,
                year = s.year.toIntOrNull() ?: 0,
                gross = s.gross.toDoubleOrNull() ?: 0.0,
                deductions = s.deductions.toDoubleOrNull() ?: 0.0,
            )
            when (res) {
                is Resource.Success -> _state.update {
                    it.copy(submitting = false, message = "Salary slip issued", month = "", year = "", gross = "", deductions = "", selected = null)
                }
                is Resource.Error -> _state.update { it.copy(submitting = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
