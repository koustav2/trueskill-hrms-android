package com.trueskill.hrms.feature.advance.data

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.advance.domain.Advance
import com.trueskill.hrms.feature.advance.domain.AdvanceRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdvanceRepositoryImpl @Inject constructor(
    private val api: AdvanceApi,
) : AdvanceRepository {
    override suspend fun list(): Resource<List<Advance>> =
        when (val res = safeApiCall { api.list() }) {
            is Resource.Success -> Resource.Success(res.data.map { Advance(it.id, it.amount, it.reason, it.status) })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun create(amount: Double, reason: String?): Resource<Advance> =
        when (val res = safeApiCall { api.create(CreateAdvanceRequest(amount, reason)) }) {
            is Resource.Success -> Resource.Success(res.data.let { Advance(it.id, it.amount, it.reason, it.status) })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
}
