package com.trueskill.hrms.feature.auth.presentation.changepassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.PasswordPolicy
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.auth.domain.usecase.ChangePasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChangePasswordUiState(
    val oldPassword: String = "",
    val newPassword: String = "",
    val confirm: String = "",
    val loading: Boolean = false,
    val error: String? = null,
) {
    val rules get() = PasswordPolicy.evaluate(newPassword)
}

sealed interface ChangePasswordEvent { data object Success : ChangePasswordEvent }

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val changePasswordUseCase: ChangePasswordUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ChangePasswordUiState())
    val state: StateFlow<ChangePasswordUiState> = _state.asStateFlow()

    private val _events = Channel<ChangePasswordEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onOld(v: String) = _state.update { it.copy(oldPassword = v, error = null) }
    fun onNew(v: String) = _state.update { it.copy(newPassword = v, error = null) }
    fun onConfirm(v: String) = _state.update { it.copy(confirm = v, error = null) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = changePasswordUseCase(s.oldPassword, s.newPassword, s.confirm)) {
                is Resource.Success -> {
                    _state.update { it.copy(loading = false) }
                    _events.send(ChangePasswordEvent.Success)
                }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
