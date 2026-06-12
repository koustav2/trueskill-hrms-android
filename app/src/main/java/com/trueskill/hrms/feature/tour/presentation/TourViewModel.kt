package com.trueskill.hrms.feature.tour.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.tour.domain.CreateTourUseCase
import com.trueskill.hrms.feature.tour.domain.GetToursUseCase
import com.trueskill.hrms.feature.tour.domain.Tour
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TourUiState(
    val loading: Boolean = true,
    val tours: List<Tour> = emptyList(),
    val showForm: Boolean = false,
    val place: String = "",
    val fromDate: String = "",
    val toDate: String = "",
    val purpose: String = "",
    val submitting: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class TourViewModel @Inject constructor(
    private val getTours: GetToursUseCase,
    private val createTour: CreateTourUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(TourUiState())
    val state: StateFlow<TourUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getTours()) {
                is Resource.Success -> _state.update { it.copy(loading = false, tours = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun toggleForm() = _state.update { it.copy(showForm = !it.showForm, error = null) }
    fun onPlace(v: String) = _state.update { it.copy(place = v) }
    fun onFrom(v: String) = _state.update { it.copy(fromDate = v) }
    fun onTo(v: String) = _state.update { it.copy(toDate = v) }
    fun onPurpose(v: String) = _state.update { it.copy(purpose = v) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            when (val res = createTour(s.place, s.fromDate, s.toDate, s.purpose.ifBlank { null })) {
                is Resource.Success -> {
                    _state.update { it.copy(submitting = false, showForm = false, place = "", fromDate = "", toDate = "", purpose = "") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(submitting = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
