package com.trueskill.hrms.feature.tour.domain

import com.trueskill.hrms.core.common.Resource
import javax.inject.Inject

data class Tour(
    val id: String,
    val place: String,
    val fromDate: String,
    val toDate: String,
    val purpose: String?,
    val status: String,
)

interface TourRepository {
    suspend fun list(): Resource<List<Tour>>
    suspend fun create(place: String, fromDate: String, toDate: String, purpose: String?): Resource<Tour>
}

class GetToursUseCase @Inject constructor(private val repo: TourRepository) {
    suspend operator fun invoke() = repo.list()
}
class CreateTourUseCase @Inject constructor(private val repo: TourRepository) {
    suspend operator fun invoke(place: String, fromDate: String, toDate: String, purpose: String?): Resource<Tour> {
        if (place.isBlank()) return Resource.Error("Place is required")
        if (fromDate.isBlank()) return Resource.Error("From date is required")
        if (toDate.isBlank()) return Resource.Error("To date is required")
        // Dates are 'YYYY-MM-DD', so a lexicographic compare is a valid chronological compare.
        if (toDate < fromDate) return Resource.Error("To date cannot be before the From date")
        return repo.create(place, fromDate, toDate, purpose)
    }
}
