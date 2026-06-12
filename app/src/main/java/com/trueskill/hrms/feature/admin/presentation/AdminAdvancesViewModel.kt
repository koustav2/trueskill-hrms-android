package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.AdminAdvance
import com.trueskill.hrms.feature.admin.domain.DecideAdvanceUseCase
import com.trueskill.hrms.feature.admin.domain.GetPendingAdvancesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminAdvancesUiState(
    val loading: Boolean = true,
    val advances: List<AdminAdvance> = emptyList(),
    val working: Boolean = false,
    val error: String? = null,
    val filter: String = "APPLIED", // APPLIED | APPROVED | REJECTED
)

@HiltViewModel
class AdminAdvancesViewModel @Inject constructor(
    private val getPending: GetPendingAdvancesUseCase,
    private val decideAdvance: DecideAdvanceUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminAdvancesUiState())
    val state: StateFlow<AdminAdvancesUiState> = _state.asStateFlow()

    init { load() }

    fun setFilter(status: String) {
        if (status == _state.value.filter) return
        _state.update { it.copy(filter = status) }
        load()
    }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getPending(_state.value.filter)) {
                is Resource.Success -> _state.update { it.copy(loading = false, advances = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun decide(id: String, status: String) {
        _state.update { it.copy(working = true, error = null) }
        viewModelScope.launch {
            when (val res = decideAdvance(id, status)) {
                is Resource.Success -> { _state.update { it.copy(working = false) }; load() }
                is Resource.Error -> _state.update { it.copy(working = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
