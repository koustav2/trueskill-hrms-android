package com.trueskill.hrms.feature.advance.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Serializable
data class AdvanceDto(
    val id: String,
    val amount: Double,
    val reason: String? = null,
    val status: String,
)

@Serializable
data class CreateAdvanceRequest(val amount: Double, val reason: String? = null)

interface AdvanceApi {
    @GET("advances")
    suspend fun list(): ApiEnvelope<List<AdvanceDto>>

    @POST("advances")
    suspend fun create(@Body body: CreateAdvanceRequest): ApiEnvelope<AdvanceDto>
}
