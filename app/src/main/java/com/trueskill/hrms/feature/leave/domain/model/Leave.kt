package com.trueskill.hrms.feature.leave.domain.model

data class Leave(
    val id: String,
    val type: String,
    val startDate: String,
    val endDate: String,
    val days: Int?,
    val remarks: String?,
    val status: String,
)

data class LeaveBalance(
    val type: String,
    val total: Int,
    val used: Int,
    val remaining: Int,
)

enum class LeaveTab(val apiValue: String, val label: String) {
    APPLIED("APPLIED", "Applied"),
    APPROVED("APPROVED", "Approved"),
    REJECTED("REJECTED", "Rejected"),
}
