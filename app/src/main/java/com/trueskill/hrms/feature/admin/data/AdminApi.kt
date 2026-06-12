package com.trueskill.hrms.feature.admin.data

import com.trueskill.hrms.core.network.ApiEnvelope
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class AdminSummaryDto(val pendingDocuments: Int = 0, val pendingLeaves: Int = 0, val activeEmployees: Int = 0)

@Serializable
data class EmployeeDto(
    val id: String,
    val employeeCode: String? = null,
    val email: String,
    val status: String,
    val fullName: String? = null,
    val department: String? = null,
    val designation: String? = null,
)

@Serializable
data class AdminDocumentDto(
    val id: String,
    val type: String,
    val fileUrl: String? = null,
    val fileUrlBack: String? = null,
    val number: String? = null,
    val status: String,
    val remarks: String? = null,
)

@Serializable
data class EmployeeDetailDto(val employee: EmployeeDto, val documents: List<AdminDocumentDto> = emptyList())

@Serializable
data class AdminLeaveDto(
    val id: String,
    val type: String,
    val startDate: String,
    val endDate: String,
    val days: Int? = null,
    val remarks: String? = null,
    val status: String,
    val employeeName: String,
    val employeeCode: String? = null,
)

@Serializable
data class AdminTourDto(
    val id: String,
    val place: String,
    val fromDate: String,
    val toDate: String,
    val purpose: String? = null,
    val status: String,
    val employeeName: String,
    val employeeCode: String? = null,
)

@Serializable
data class AdminAdvanceDto(
    val id: String,
    val amount: Double,
    val reason: String? = null,
    val status: String,
    val employeeName: String,
    val employeeCode: String? = null,
)

@Serializable
data class AdminAttendanceDto(
    val id: String,
    val date: String,
    val employeeName: String,
    val employeeCode: String? = null,
    val status: String? = null,
    val checkIn: String? = null,
    val checkOut: String? = null,
    val selfieUrl: String? = null,
    val checkInAddress: String? = null,
    val checkOutAddress: String? = null,
)

@Serializable
data class DecisionRequest(val status: String, val remarks: String? = null)

@Serializable
data class StatusRequest(val action: String) // SUSPEND | REACTIVATE

@Serializable
data class NoticeRequest(val title: String, val body: String)

@Serializable
data class CreateSalaryRequest(
    val userId: String,
    val month: Int,
    val year: Int,
    val gross: Double,
    val deductions: Double,
)

interface AdminApi {
    @GET("admin/summary")
    suspend fun summary(): ApiEnvelope<AdminSummaryDto>

    @GET("admin/employees")
    suspend fun employees(@Query("status") status: String? = null): ApiEnvelope<List<EmployeeDto>>

    @GET("admin/employees/{id}")
    suspend fun employee(@Path("id") id: String): ApiEnvelope<EmployeeDetailDto>

    @PUT("admin/employees/{id}/status")
    suspend fun setEmployeeStatus(@Path("id") id: String, @Body body: StatusRequest): ApiEnvelope<JsonElement>

    @GET("admin/leaves")
    suspend fun leaves(@Query("status") status: String = "APPLIED"): ApiEnvelope<List<AdminLeaveDto>>

    @GET("admin/tours")
    suspend fun tours(@Query("status") status: String = "APPLIED"): ApiEnvelope<List<AdminTourDto>>

    @GET("admin/advances")
    suspend fun advances(@Query("status") status: String = "APPLIED"): ApiEnvelope<List<AdminAdvanceDto>>

    @GET("admin/attendance")
    suspend fun attendance(
        @Query("date") date: String? = null,
        @Query("userId") userId: String? = null,
    ): ApiEnvelope<List<AdminAttendanceDto>>

    @PUT("documents/{id}/verify")
    suspend fun verifyDocument(@Path("id") id: String, @Body body: DecisionRequest): ApiEnvelope<JsonElement>

    @PUT("leaves/{id}/decision")
    suspend fun decideLeave(@Path("id") id: String, @Body body: DecisionRequest): ApiEnvelope<JsonElement>

    @PUT("tours/{id}/decision")
    suspend fun decideTour(@Path("id") id: String, @Body body: DecisionRequest): ApiEnvelope<JsonElement>

    @PUT("advances/{id}/decision")
    suspend fun decideAdvance(@Path("id") id: String, @Body body: DecisionRequest): ApiEnvelope<JsonElement>

    @POST("notices")
    suspend fun postNotice(@Body body: NoticeRequest): ApiEnvelope<JsonElement>

    @POST("salary-slips")
    suspend fun createSalary(@Body body: CreateSalaryRequest): ApiEnvelope<JsonElement>
}
