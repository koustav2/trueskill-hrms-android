package com.trueskill.hrms.feature.auth.presentation.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.PasswordPolicy
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.auth.domain.usecase.LoginUseCase
import com.trueskill.hrms.feature.auth.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
) {
    val passwordRules get() = PasswordPolicy.evaluate(password)
}

sealed interface RegisterEvent { data object Registered : RegisterEvent }

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerUseCase: RegisterUseCase,
    private val loginUseCase: LoginUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onFullName(v: String) = _state.update { it.copy(fullName = v, error = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPhone(v: String) = _state.update { it.copy(phone = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }

    fun register() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = registerUseCase(s.fullName, s.email, s.phone, s.password)) {
                is Resource.Success -> {
                    // OTP verification is disabled for now: auto-login right after register
                    // using the same credentials, then proceed to document upload.
                    when (val login = loginUseCase(s.email, s.password)) {
                        is Resource.Success -> {
                            _state.update { it.copy(loading = false) }
                            _events.send(RegisterEvent.Registered)
                        }
                        is Resource.Error -> _state.update { it.copy(loading = false, error = login.message) }
                        Resource.Loading -> Unit
                    }
                }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
