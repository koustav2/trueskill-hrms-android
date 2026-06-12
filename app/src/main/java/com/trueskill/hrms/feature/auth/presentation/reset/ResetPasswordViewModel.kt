package com.trueskill.hrms.feature.auth.presentation.reset

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.PasswordPolicy
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.auth.domain.usecase.ResetPasswordUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResetPasswordUiState(
    val token: String = "",
    val newPassword: String = "",
    val confirm: String = "",
    val loading: Boolean = false,
    val error: String? = null,
) {
    val rules get() = PasswordPolicy.evaluate(newPassword)
}

sealed interface ResetEvent { data object Success : ResetEvent }

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ResetPasswordUiState())
    val state: StateFlow<ResetPasswordUiState> = _state.asStateFlow()

    private val _events = Channel<ResetEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onToken(v: String) = _state.update { it.copy(token = v, error = null) }
    fun onNew(v: String) = _state.update { it.copy(newPassword = v, error = null) }
    fun onConfirm(v: String) = _state.update { it.copy(confirm = v, error = null) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = resetPasswordUseCase(s.token, s.newPassword, s.confirm)) {
                is Resource.Success -> { _state.update { it.copy(loading = false) }; _events.send(ResetEvent.Success) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
