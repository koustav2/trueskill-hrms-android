package com.trueskill.hrms.feature.leave.domain.repository

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.leave.domain.model.Leave
import com.trueskill.hrms.feature.leave.domain.model.LeaveBalance

interface LeaveRepository {
    suspend fun getLeaves(status: String?): Resource<List<Leave>>
    suspend fun getBalance(): Resource<List<LeaveBalance>>
    suspend fun applyLeave(type: String, startDate: String, endDate: String, remarks: String?): Resource<Leave>
}
