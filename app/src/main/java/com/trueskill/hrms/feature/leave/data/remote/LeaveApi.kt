package com.trueskill.hrms.feature.leave.data.remote

import com.trueskill.hrms.core.network.ApiEnvelope
import com.trueskill.hrms.feature.leave.data.remote.dto.ApplyLeaveRequest
import com.trueskill.hrms.feature.leave.data.remote.dto.LeaveBalanceDto
import com.trueskill.hrms.feature.leave.data.remote.dto.LeaveDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface LeaveApi {
    @GET("leaves")
    suspend fun getLeaves(@Query("status") status: String? = null): ApiEnvelope<List<LeaveDto>>

    @GET("leaves/balance")
    suspend fun getBalance(): ApiEnvelope<List<LeaveBalanceDto>>

    @POST("leaves")
    suspend fun applyLeave(@Body body: ApplyLeaveRequest): ApiEnvelope<LeaveDto>
}
