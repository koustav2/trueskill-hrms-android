package com.trueskill.hrms.feature.tour.data

import com.trueskill.hrms.core.common.Resource
import com.trueskill.hrms.core.network.safeApiCall
import com.trueskill.hrms.feature.tour.domain.Tour
import com.trueskill.hrms.feature.tour.domain.TourRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TourRepositoryImpl @Inject constructor(
    private val api: TourApi,
) : TourRepository {
    override suspend fun list(): Resource<List<Tour>> =
        when (val res = safeApiCall { api.list() }) {
            is Resource.Success -> Resource.Success(res.data.map { it.toDomain() })
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }

    override suspend fun create(place: String, fromDate: String, toDate: String, purpose: String?): Resource<Tour> =
        when (val res = safeApiCall { api.create(CreateTourRequest(place, fromDate, toDate, purpose)) }) {
            is Resource.Success -> Resource.Success(res.data.toDomain())
            is Resource.Error -> res
            Resource.Loading -> Resource.Loading
        }
}

private fun TourDto.toDomain() = Tour(id, place, fromDate, toDate, purpose, status)
