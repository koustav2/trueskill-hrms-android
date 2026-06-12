package com.trueskill.hrms.feature.advance.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.advance.domain.Advance
import com.trueskill.hrms.feature.advance.domain.CreateAdvanceUseCase
import com.trueskill.hrms.feature.advance.domain.GetAdvancesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdvanceUiState(
    val loading: Boolean = true,
    val advances: List<Advance> = emptyList(),
    val showForm: Boolean = false,
    val amount: String = "",
    val reason: String = "",
    val submitting: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AdvanceViewModel @Inject constructor(
    private val getAdvances: GetAdvancesUseCase,
    private val createAdvance: CreateAdvanceUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdvanceUiState())
    val state: StateFlow<AdvanceUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getAdvances()) {
                is Resource.Success -> _state.update { it.copy(loading = false, advances = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun toggleForm() = _state.update { it.copy(showForm = !it.showForm, error = null) }
    fun onAmount(v: String) = _state.update { it.copy(amount = v.filter { c -> c.isDigit() || c == '.' }) }
    fun onReason(v: String) = _state.update { it.copy(reason = v) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            when (val res = createAdvance(s.amount.toDoubleOrNull() ?: 0.0, s.reason.ifBlank { null })) {
                is Resource.Success -> {
                    _state.update { it.copy(submitting = false, showForm = false, amount = "", reason = "") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(submitting = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
