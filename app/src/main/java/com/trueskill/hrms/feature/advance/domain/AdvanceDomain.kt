package com.trueskill.hrms.feature.advance.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class Advance(val id: String, val amount: Double, val reason: String?, val status: String)

interface AdvanceRepository {
    suspend fun list(): Resource<List<Advance>>
    suspend fun create(amount: Double, reason: String?): Resource<Advance>
}

class GetAdvancesUseCase @Inject constructor(private val repo: AdvanceRepository) {
    suspend operator fun invoke() = repo.list()
}
class CreateAdvanceUseCase @Inject constructor(private val repo: AdvanceRepository) {
    suspend operator fun invoke(amount: Double, reason: String?): Resource<Advance> {
        if (amount <= 0) return Resource.Error("Enter a valid amount")
        return repo.create(amount, reason)
    }
}
