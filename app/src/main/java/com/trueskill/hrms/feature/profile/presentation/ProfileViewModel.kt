package com.trueskill.hrms.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.profile.domain.model.Profile
import com.trueskill.hrms.feature.profile.domain.usecase.GetProfileUseCase
import com.trueskill.hrms.feature.profile.domain.usecase.UpdateProfileUseCase
import com.trueskill.hrms.feature.profile.domain.usecase.UploadAvatarUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val loading: Boolean = true,
    val profile: Profile? = null,
    val error: String? = null,
    // Edit form
    val editing: Boolean = false,
    val fullName: String = "",
    val phone: String = "",
    val address: String = "",
    val pincode: String = "",
    val saving: Boolean = false,
    val saveError: String? = null,
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val uploadAvatarUseCase: UploadAvatarUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getProfileUseCase()) {
                is Resource.Success -> _state.update { it.copy(loading = false, profile = res.data) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun startEditing() {
        val p = _state.value.profile ?: return
        _state.update {
            it.copy(
                editing = true,
                fullName = p.fullName,
                phone = p.phone ?: "",
                address = p.address ?: "",
                pincode = p.pincode ?: "",
                saveError = null,
            )
        }
    }

    fun cancelEditing() = _state.update { it.copy(editing = false) }
    fun onFullName(v: String) = _state.update { it.copy(fullName = v) }
    fun onPhone(v: String) = _state.update { it.copy(phone = v) }
    fun onAddress(v: String) = _state.update { it.copy(address = v) }
    fun onPincode(v: String) = _state.update { it.copy(pincode = v) }

    fun uploadAvatar(fileUri: String) {
        viewModelScope.launch {
            when (uploadAvatarUseCase(fileUri)) {
                is Resource.Success -> load()
                is Resource.Error -> Unit
                Resource.Loading -> Unit
            }
        }
    }

    fun save() {
        val s = _state.value
        _state.update { it.copy(saving = true, saveError = null) }
        viewModelScope.launch {
            when (val res = updateProfileUseCase(s.fullName, s.phone.ifBlank { null }, s.address.ifBlank { null }, s.pincode.ifBlank { null })) {
                is Resource.Success -> _state.update { it.copy(saving = false, editing = false, profile = res.data) }
                is Resource.Error -> _state.update { it.copy(saving = false, saveError = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
