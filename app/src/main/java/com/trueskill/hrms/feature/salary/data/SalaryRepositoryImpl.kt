package com.trueskill.hrms.feature.salary.data

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.salary.domain.SalaryRepository
import com.trueskill.hrms.feature.salary.domain.SalarySlip
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SalaryRepositoryImpl @Inject constructor(
    private val api: SalaryApi,
) : SalaryRepository {
    override suspend fun list(): Resource<List<SalarySlip>> =
        when (val res = safeApiCall { api.list() }) {
            is Resource.Success -> Resource.Success(res.data.map { SalarySlip(it.id, it.monthName, it.year, it.gross, it.deductions, it.net) })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
}
