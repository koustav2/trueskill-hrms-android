package com.trueskill.hrms.feature.tour.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Serializable
data class TourDto(
    val id: String,
    val place: String,
    val fromDate: String,
    val toDate: String,
    val purpose: String? = null,
    val status: String,
)

@Serializable
data class CreateTourRequest(val place: String, val fromDate: String, val toDate: String, val purpose: String? = null)

interface TourApi {
    @GET("tours")
    suspend fun list(): ApiEnvelope<List<TourDto>>

    @POST("tours")
    suspend fun create(@Body body: CreateTourRequest): ApiEnvelope<TourDto>
}
