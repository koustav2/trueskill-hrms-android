package com.trueskill.hrms.feature.documents.data

import android.content.Context
import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.core.network.toMultipart
import com.trueskill.hrms.feature.documents.domain.DocumentsRepository
import com.trueskill.hrms.feature.documents.domain.EmployeeDocument
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentsRepositoryImpl @Inject constructor(
    private val api: DocumentsApi,
    @ApplicationContext private val context: Context,
) : DocumentsRepository {

    override suspend fun list(): Resource<List<EmployeeDocument>> =
        when (val r = safeApiCall { api.list() }) {
            is Resource.Success -> Resource.Success(r.data.map { it.toDomain() })
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }

    override suspend fun upload(type: String, fileUri: String, fileBackUri: String?): Resource<EmployeeDocument> {
        val part = context.toMultipart(fileUri, "file")
            ?: return Resource.Error("Couldn't read the selected file")
        val backPart = fileBackUri?.let { context.toMultipart(it, "fileBack") }
        return when (val r = safeApiCall { api.upload(type.lowercase(), part, backPart) }) {
            is Resource.Success -> Resource.Success(r.data.toDomain())
            is Resource.Error -> r
            Resource.Loading -> Resource.Loading
        }
    }
}

private fun DocumentDto.toDomain() = EmployeeDocument(id, type, status, remarks)
