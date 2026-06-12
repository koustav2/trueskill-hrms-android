package com.trueskill.hrms.feature.admin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.admin.domain.PostNoticeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PostNoticeUiState(
    val title: String = "",
    val body: String = "",
    val submitting: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AdminPostNoticeViewModel @Inject constructor(
    private val postNotice: PostNoticeUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(PostNoticeUiState())
    val state: StateFlow<PostNoticeUiState> = _state.asStateFlow()

    private val _done = Channel<Unit>(Channel.BUFFERED)
    val done = _done.receiveAsFlow()

    fun onTitle(v: String) = _state.update { it.copy(title = v, error = null) }
    fun onBody(v: String) = _state.update { it.copy(body = v, error = null) }

    fun submit() {
        val s = _state.value
        _state.update { it.copy(submitting = true, error = null) }
        viewModelScope.launch {
            when (val res = postNotice(s.title, s.body)) {
                is Resource.Success -> { _state.update { it.copy(submitting = false) }; _done.send(Unit) }
                is Resource.Error -> _state.update { it.copy(submitting = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
