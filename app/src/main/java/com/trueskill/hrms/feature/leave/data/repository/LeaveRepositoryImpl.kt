package com.trueskill.hrms.feature.leave.data.repository

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.leave.data.remote.LeaveApi
import com.trueskill.hrms.feature.leave.data.remote.dto.ApplyLeaveRequest
import com.trueskill.hrms.feature.leave.data.remote.dto.LeaveDto
import com.trueskill.hrms.feature.leave.domain.model.Leave
import com.trueskill.hrms.feature.leave.domain.model.LeaveBalance
import com.trueskill.hrms.feature.leave.domain.repository.LeaveRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LeaveRepositoryImpl @Inject constructor(
    private val api: LeaveApi,
) : LeaveRepository {

    override suspend fun getLeaves(status: String?): Resource<List<Leave>> =
        when (val res = safeApiCall { api.getLeaves(status) }) {
            is Resource.Success -> Resource.Success(res.data.map { it.toDomain() })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun getBalance(): Resource<List<LeaveBalance>> =
        when (val res = safeApiCall { api.getBalance() }) {
            is Resource.Success -> Resource.Success(res.data.map { LeaveBalance(it.type, it.total, it.used, it.remaining) })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun applyLeave(
        type: String,
        startDate: String,
        endDate: String,
        remarks: String?,
    ): Resource<Leave> =
        when (val res = safeApiCall { api.applyLeave(ApplyLeaveRequest(type, startDate, endDate, remarks)) }) {
            is Resource.Success -> Resource.Success(res.data.toDomain())
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
}

private fun LeaveDto.toDomain() = Leave(id, type, startDate, endDate, days, remarks, status)
