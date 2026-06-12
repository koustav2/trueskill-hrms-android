package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.AdminTour
import com.trueskill.hrms.feature.admin.domain.DecideTourUseCase
import com.trueskill.hrms.feature.admin.domain.GetPendingToursUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminToursUiState(
    val loading: Boolean = true,
    val tours: List<AdminTour> = emptyList(),
    val working: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AdminToursViewModel @Inject constructor(
    private val getPending: GetPendingToursUseCase,
    private val decideTour: DecideTourUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(AdminToursUiState())
    val state: StateFlow<AdminToursUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getPending()) {
                is Resource.Success -> _state.update { it.copy(loading = false, tours = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun decide(id: String, status: String) {
        _state.update { it.copy(working = true, error = null) }
        viewModelScope.launch {
            when (val res = decideTour(id, status)) {
                is Resource.Success -> { _state.update { it.copy(working = false) }; load() }
                is Resource.Error -> _state.update { it.copy(working = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
