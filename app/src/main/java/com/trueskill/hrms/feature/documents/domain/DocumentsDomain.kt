package com.trueskill.hrms.feature.documents.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class EmployeeDocument(
    val id: String,
    val type: String,
    val status: String,
    val remarks: String?,
)

interface DocumentsRepository {
    suspend fun list(): Resource<List<EmployeeDocument>>
    suspend fun upload(type: String, fileUri: String, fileBackUri: String?): Resource<EmployeeDocument>
}

class GetDocumentsUseCase @Inject constructor(private val repo: DocumentsRepository) {
    suspend operator fun invoke() = repo.list()
}
class UploadDocumentUseCase @Inject constructor(private val repo: DocumentsRepository) {
    suspend operator fun invoke(type: String, fileUri: String, fileBackUri: String? = null) =
        repo.upload(type, fileUri, fileBackUri)
}
