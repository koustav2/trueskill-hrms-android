package com.trueskill.hrms.feature.salary.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import retrofit2.http.GET

@Serializable
data class SalarySlipDto(
    val id: String,
    val month: Int,
    val monthName: String,
    val year: Int,
    val gross: Double,
    val deductions: Double,
    val net: Double,
    val pdfUrl: String? = null,
)

interface SalaryApi {
    @GET("salary-slips")
    suspend fun list(): ApiEnvelope<List<SalarySlipDto>>
}
