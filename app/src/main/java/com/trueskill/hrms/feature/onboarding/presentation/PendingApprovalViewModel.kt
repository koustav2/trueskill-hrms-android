package com.trueskill.hrms.feature.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.datastore.SessionManager
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.auth.domain.repository.AuthRepository
import com.trueskill.hrms.feature.documents.domain.EmployeeDocument
import com.trueskill.hrms.feature.documents.domain.GetDocumentsUseCase
import com.trueskill.hrms.feature.profile.data.remote.ProfileApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PendingUiState(
    val checking: Boolean = false,
    val status: String? = null,
    val message: String? = null,
    val verifiedCount: Int = 0,
    val totalRequired: Int = 4,
    val rejected: List<EmployeeDocument> = emptyList(),
) {
    val hasRejections: Boolean get() = rejected.isNotEmpty()
}

sealed interface PendingEvent {
    data object Approved : PendingEvent       // status == ACTIVE → go to dashboard
    data object LoggedOut : PendingEvent      // user signed out → back to login
}

/**
 * Backs the "awaiting HR verification" screen. Re-fetches the current account
 * status from the server; once HR has verified all documents the account becomes
 * ACTIVE and the user is forwarded to the dashboard.
 */
@HiltViewModel
class PendingApprovalViewModel @Inject constructor(
    private val profileApi: ProfileApi,
    private val sessionManager: SessionManager,
    private val authRepository: AuthRepository,
    private val getDocuments: GetDocumentsUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(PendingUiState())
    val state: StateFlow<PendingUiState> = _state.asStateFlow()

    private val _events = Channel<PendingEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init { refresh() }

    fun refresh() {
        _state.update { it.copy(checking = true, message = null) }
        viewModelScope.launch {
            // 1) Current account status.
            when (val res = safeApiCall { profileApi.getProfile() }) {
                is Resource.Success -> {
                    val status = res.data.status
                    if (status != null) sessionManager.saveStatus(status)
                    if (status == "ACTIVE") {
                        _state.update { it.copy(checking = false, status = status) }
                        _events.send(PendingEvent.Approved)
                        return@launch
                    }
                    _state.update { it.copy(status = status) }
                }
                is Resource.Error -> {
                    _state.update { it.copy(checking = false, message = res.message) }
                    return@launch
                }
                Resource.Loading -> Unit
            }
            // 2) Per-document progress so the user sees what's verified / rejected.
            when (val docs = getDocuments()) {
                is Resource.Success -> {
                    val verified = docs.data.count { it.status == "VERIFIED" }
                    val rejected = docs.data.filter { it.status == "REJECTED" }
                    _state.update {
                        it.copy(
                            checking = false,
                            verifiedCount = verified,
                            rejected = rejected,
                            message = if (rejected.isEmpty()) "Still awaiting verification." else null,
                        )
                    }
                }
                is Resource.Error -> _state.update { it.copy(checking = false, message = docs.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _events.send(PendingEvent.LoggedOut)
        }
    }
}
