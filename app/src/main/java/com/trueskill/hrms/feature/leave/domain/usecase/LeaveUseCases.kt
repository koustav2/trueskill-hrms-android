package com.trueskill.hrms.feature.leave.domain.usecase

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.feature.leave.domain.model.Leave
import com.trueskill.hrms.feature.leave.domain.model.LeaveBalance
import com.trueskill.hrms.feature.leave.domain.repository.LeaveRepository
import javax.inject.Inject

class GetLeavesUseCase @Inject constructor(private val repo: LeaveRepository) {
    suspend operator fun invoke(status: String?): Resource<List<Leave>> = repo.getLeaves(status)
}

class GetLeaveBalanceUseCase @Inject constructor(private val repo: LeaveRepository) {
    suspend operator fun invoke(): Resource<List<LeaveBalance>> = repo.getBalance()
}

class ApplyLeaveUseCase @Inject constructor(private val repo: LeaveRepository) {
    suspend operator fun invoke(type: String, startDate: String, endDate: String, remarks: String?): Resource<Leave> {
        if (type.isBlank()) return Resource.Error("Select a leave type")
        if (startDate.isBlank() || endDate.isBlank()) return Resource.Error("Select start and end dates")
        return repo.applyLeave(type, startDate, endDate, remarks)
    }
}
