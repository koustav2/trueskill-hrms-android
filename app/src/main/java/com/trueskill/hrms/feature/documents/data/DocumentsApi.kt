package com.trueskill.hrms.feature.documents.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

@Serializable
data class DocumentDto(
    val id: String,
    val type: String,
    val fileUrl: String? = null,
    val fileUrlBack: String? = null,
    val status: String,
    val remarks: String? = null,
)

interface DocumentsApi {
    @GET("documents")
    suspend fun list(): ApiEnvelope<List<DocumentDto>>

    @Multipart
    @POST("documents/{type}")
    suspend fun upload(
        @Path("type") type: String,
        @Part file: MultipartBody.Part,
        @Part fileBack: MultipartBody.Part? = null,
    ): ApiEnvelope<DocumentDto>
}
