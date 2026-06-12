package com.trueskill.hrms.feature.notices.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.notices.domain.AppNotification
import com.trueskill.hrms.feature.notices.domain.GetNoticesUseCase
import com.trueskill.hrms.feature.notices.domain.GetNotificationsUseCase
import com.trueskill.hrms.feature.notices.domain.MarkNotificationReadUseCase
import com.trueskill.hrms.feature.notices.domain.Notice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NoticesUiState(
    val loading: Boolean = true,
    val notices: List<Notice> = emptyList(),
    val notifications: List<AppNotification> = emptyList(),
    val error: String? = null,
)

@HiltViewModel
class NoticesViewModel @Inject constructor(
    private val getNotices: GetNoticesUseCase,
    private val getNotifications: GetNotificationsUseCase,
    private val markRead: MarkNotificationReadUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(NoticesUiState())
    val state: StateFlow<NoticesUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getNotices()) {
                is Resource.Success -> _state.update { it.copy(notices = res.data) }
                is Resource.Error -> _state.update { it.copy(error = res.message) }
                Resource.Loading -> Unit
            }
            when (val n = getNotifications()) {
                is Resource.Success -> _state.update { it.copy(notifications = n.data) }
                is Resource.Error -> _state.update { it.copy(error = it.error ?: n.message) }
                Resource.Loading -> Unit
            }
            _state.update { it.copy(loading = false) }
        }
    }

    fun onNotificationClick(n: AppNotification) {
        if (n.read) return
        viewModelScope.launch {
            markRead(n.id)
            load()
        }
    }
}
