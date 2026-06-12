package com.trueskill.hrms.feature.attendance.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

@Serializable
data class AttendanceDto(
    val id: String? = null,
    val date: String,
    val checkIn: String? = null,
    val checkOut: String? = null,
    val totalMinutes: Int? = null,
    val status: String? = null,
    val checkInAddress: String? = null,
    val checkOutAddress: String? = null,
)

@Serializable
data class CheckOutBody(
    val lat: Double? = null,
    val lng: Double? = null,
    val address: String? = null,
)

interface AttendanceApi {
    @GET("attendance/today")
    suspend fun today(): ApiEnvelope<AttendanceDto>

    /** Check-in always carries a live selfie; latitude/longitude are best-effort. */
    @Multipart
    @POST("attendance/check-in")
    suspend fun checkIn(
        @Part selfie: MultipartBody.Part,
        @Part("lat") lat: RequestBody? = null,
        @Part("lng") lng: RequestBody? = null,
        @Part("address") address: RequestBody? = null,
    ): ApiEnvelope<AttendanceDto>

    @POST("attendance/check-out")
    suspend fun checkOut(@Body body: CheckOutBody): ApiEnvelope<AttendanceDto>

    @GET("attendance")
    suspend fun history(
        @Query("month") month: Int? = null,
        @Query("year") year: Int? = null,
    ): ApiEnvelope<List<AttendanceDto>>
}
