package com.trueskill.hrms.feature.salary.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.salary.domain.GetSalarySlipsUseCase
import com.trueskill.hrms.feature.salary.domain.SalarySlip
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SalaryUiState(
    val loading: Boolean = true,
    val slips: List<SalarySlip> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class SalaryViewModel @Inject constructor(
    private val getSlips: GetSalarySlipsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SalaryUiState())
    val state: StateFlow<SalaryUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getSlips()) {
                is Resource.Success -> _state.update { it.copy(loading = false, slips = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
