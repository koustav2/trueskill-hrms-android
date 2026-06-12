package com.trueskill.hrms.feature.documents.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.documents.domain.EmployeeDocument
import com.trueskill.hrms.feature.documents.domain.GetDocumentsUseCase
import com.trueskill.hrms.feature.documents.domain.UploadDocumentUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DocumentsUiState(
    val loading: Boolean = true,
    val byType: Map<String, EmployeeDocument> = emptyMap(),
    val uploadingType: String? = null,
    val message: String? = null,
    val error: String? = null,
) {
    val allUploaded: Boolean
        get() = listOf("AADHAR", "PAN", "BANK", "QUALIFICATION").all { byType.containsKey(it) }
}

@HiltViewModel
class DocumentsViewModel @Inject constructor(
    private val getDocuments: GetDocumentsUseCase,
    private val uploadDocument: UploadDocumentUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(DocumentsUiState())
    val state: StateFlow<DocumentsUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val res = getDocuments()) {
                is Resource.Success -> _state.update { it.copy(loading = false, byType = res.data.associateBy { d -> d.type }) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }

    fun upload(type: String, fileUri: String, fileBackUri: String? = null) {
        _state.update { it.copy(uploadingType = type, error = null, message = null) }
        viewModelScope.launch {
            when (val res = uploadDocument(type, fileUri, fileBackUri)) {
                is Resource.Success -> {
                    _state.update { it.copy(uploadingType = null, message = "$type uploaded") }
                    load()
                }
                is Resource.Error -> _state.update { it.copy(uploadingType = null, error = res.message) }
                Resource.Loading -> Unit
            }
        }
    }
}
