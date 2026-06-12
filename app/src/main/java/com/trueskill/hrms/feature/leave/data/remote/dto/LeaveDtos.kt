package com.trueskill.hrms.feature.leave.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LeaveDto(
    val id: String,
    val type: String,
    val startDate: String,
    val endDate: String,
    val days: Int? = null,
    val remarks: String? = null,
    val status: String,
)

@Serializable
data class LeaveBalanceDto(
    val type: String,
    val total: Int,
    val used: Int,
    val remaining: Int,
)

@Serializable
data class ApplyLeaveRequest(
    val type: String,
    val startDate: String,
    val endDate: String,
    val remarks: String? = null,
)
