package com.trueskill.hrms.feature.salary.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class SalarySlip(
    val id: String,
    val monthName: String,
    val year: Int,
    val gross: Double,
    val deductions: Double,
    val net: Double,
)

interface SalaryRepository {
    suspend fun list(): Resource<List<SalarySlip>>
}

class GetSalarySlipsUseCase @Inject constructor(private val repo: SalaryRepository) {
    suspend operator fun invoke() = repo.list()
}
