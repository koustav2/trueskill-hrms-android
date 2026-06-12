package com.trueskill.hrms.feature.auth.presentation.verify

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.navigation.Screen
import com.trueskill.hrms.feature.auth.domain.usecase.ResendOtpUseCase
import com.trueskill.hrms.feature.auth.domain.usecase.VerifyEmailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VerifyOtpUiState(
    val email: String = "",
    val otp: String = "",
    val loading: Boolean = false,
    val message: String? = null,
    val error: String? = null,
)

sealed interface VerifyEvent { data object Verified : VerifyEvent }

@HiltViewModel
class VerifyOtpViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val verifyEmail: VerifyEmailUseCase,
    private val resendOtp: ResendOtpUseCase,
) : ViewModel() {
    private val email: String = savedStateHandle.get<String>(Screen.VerifyOtp.ARG).orEmpty()

    private val _state = MutableStateFlow(VerifyOtpUiState(email = email))
    val state: StateFlow<VerifyOtpUiState> = _state.asStateFlow()

    private val _events = Channel<VerifyEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onOtp(v: String) = _state.update { it.copy(otp = v.filter(Char::isDigit).take(6), error = null) }

    fun verify() {
        val s = _state.value
        _state.update { it.copy(loading = true, error = null, message = null) }
        viewModelScope.launch {
            when (val res = verifyEmail(s.email, s.otp)) {
                is Resource.Success -> { _state.update { it.copy(loading = false) }; _events.send(VerifyEvent.Verified) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun resend() {
        viewModelScope.launch {
            when (resendOtp(_state.value.email)) {
                is Resource.Success -> _state.update { it.copy(message = "A new code has been sent") }
                is Resource.Error -> Unit
                Resource.Loading -> Unit
            }
        }
    }
}
