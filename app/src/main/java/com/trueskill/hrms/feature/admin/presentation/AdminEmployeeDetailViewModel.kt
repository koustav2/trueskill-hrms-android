package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.navigation.Screen
import com.trueskill.hrms.feature.admin.domain.EmployeeDetail
import com.trueskill.hrms.feature.admin.domain.GetEmployeeDetailUseCase
import com.trueskill.hrms.feature.admin.domain.SetEmployeeStatusUseCase
import com.trueskill.hrms.feature.admin.domain.VerifyDocumentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AdminEmployeeDetailUiState(
    val loading: Boolean = true,
    val detail: EmployeeDetail? = null,
    val working: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

@HiltViewModel
class AdminEmployeeDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDetail: GetEmployeeDetailUseCase,
    private val verifyDoc: VerifyDocumentUseCase,
    private val setStatusUseCase: SetEmployeeStatusUseCase,
) : ViewModel() {
    private val employeeId: String = checkNotNull(savedStateHandle[Screen.AdminEmployeeDetail.ARG])

    private val _state = MutableStateFlow(AdminEmployeeDetailUiState())
    val state: StateFlow<AdminEmployeeDetailUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getDetail(employeeId)) {
                is Resource.Success -> _state.update { it.copy(loading = false, detail = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun review(documentId: String, status: String) {
        _state.update { it.copy(working = true, message = null, error = null) }
        viewModelScope.launch {
            when (val res = verifyDoc(documentId, status, null)) {
                is Resource.Success -> {
                    _state.update { it.copy(working = false, message = "Document $status") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(working = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    /** action = "SUSPEND" or "REACTIVATE" */
    fun setStatus(action: String) {
        _state.update { it.copy(working = true, message = null, error = null) }
        viewModelScope.launch {
            when (val res = setStatusUseCase(employeeId, action)) {
                is Resource.Success -> {
                    _state.update { it.copy(working = false, message = if (action == "SUSPEND") "Employee suspended" else "Employee reactivated") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(working = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
